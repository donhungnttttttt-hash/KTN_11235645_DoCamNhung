package vn.syp.tms.workitem;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.syp.tms.identity.IdentityService;
import vn.syp.tms.project.ProjectAudit;
import vn.syp.tms.shared.search.MultiWordSearch;
import vn.syp.tms.testcase.TestDocumentService;
import static vn.syp.tms.workitem.WorkItemStore.*;

/** Feature issues retain work-item identity without any run/device/retest/QA-answer prerequisite. */
@Service @Transactional
public class FeatureIssueService {
    private final WorkItemStore db;
    private final IdentityService identity;
    private final ProjectAudit audit;
    private final TestDocumentService documents;
    private final ObjectMapper json;
    private final TicketResponsibilities responsibilities;
    private final TicketNotifications notifications;
    public FeatureIssueService(WorkItemStore db,IdentityService identity,ProjectAudit audit,TestDocumentService documents,ObjectMapper json){this.db=db;this.identity=identity;this.audit=audit;this.documents=documents;this.json=json;this.responsibilities=new TicketResponsibilities(db,identity,audit);this.notifications=new TicketNotifications(db,identity);}
    record Actor(String user,Long membership,boolean manager,boolean worker,boolean archived) {}
    private static final String FROM="""
        FROM work_items w JOIN work_item_feature_context x ON x.project_id=w.project_id AND x.work_item_id=w.id
        JOIN testing_features f ON f.project_id=x.project_id AND f.id=x.feature_id
        LEFT JOIN import_batches d ON d.project_id=x.project_id AND d.id=x.document_id
        LEFT JOIN import_rows ir ON ir.project_id=x.project_id AND ir.batch_id=x.document_id AND ir.id=x.row_id
        LEFT JOIN test_cases tc ON tc.project_id=ir.project_id AND tc.id=ir.target_case_id
        LEFT JOIN bug_details b ON b.project_id=w.project_id AND b.work_item_id=w.id
        LEFT JOIN qa_details q ON q.project_id=w.project_id AND q.work_item_id=w.id
        JOIN identity_users author ON author.id=x.created_by_user_id
        LEFT JOIN project_memberships am ON am.project_id=w.project_id AND am.id=w.assignee_membership_id
        LEFT JOIN identity_users assignee ON assignee.id=am.user_id
        LEFT JOIN identity_profiles ap ON ap.user_id=assignee.id
        LEFT JOIN identity_users verifier ON verifier.id=x.verifier_user_id
        LEFT JOIN ticket_qa_bug_links ql ON ql.project_id=w.project_id AND ql.qa_id=w.id
        LEFT JOIN work_items linked_bug ON linked_bug.project_id=ql.project_id AND linked_bug.id=ql.bug_id
        LEFT JOIN ticket_qa_bug_links bl ON bl.project_id=w.project_id AND bl.bug_id=w.id
        LEFT JOIN work_items linked_qa ON linked_qa.project_id=bl.project_id AND linked_qa.id=bl.qa_id
        JOIN ticket_workflow_metrics tw ON tw.project_id=w.project_id AND tw.work_item_id=w.id
        JOIN work_item_statuses s ON s.code=w.status_code
        """;
    private static final String SELECT="""
        SELECT w.id,w.item_key AS `key`,w.item_type AS type,w.title,w.description,w.status_code AS status,s.label_vi AS statusLabel,
        w.priority_code AS priority,w.assignee_membership_id AS assigneeMembershipId,assignee.display_name AS assignee,
        CASE WHEN ap.avatar IS NOT NULL THEN ap.profile_version END AS _assigneeAvatarVersion,
        w.lock_version AS version,w.created_at AS createdAt,w.updated_at AS updatedAt,x.created_by_user_id AS createdByUserId,
        author.display_name AS creator,x.feature_id AS featureId,f.name AS featureName,
        f.environment AS featureEnvironment,f.description AS featureDescription,x.document_id AS documentId,d.file_name AS fileName,
        x.row_id AS rowId,COALESCE(NULLIF(ir.source_case_key,''),tc.case_no) AS caseNo,x.monkey,x.deleted_at AS deletedAt,
        f.archived_at AS featureArchivedAt,d.archived_at AS documentArchivedAt,
        COALESCE(b.steps,JSON_UNQUOTE(JSON_EXTRACT(q.context_snapshot,'$.steps')),'') AS steps,
        COALESCE(b.expected_result,JSON_UNQUOTE(JSON_EXTRACT(q.context_snapshot,'$.expectedResult')),'') AS expectedResult,
        COALESCE(b.actual_result,JSON_UNQUOTE(JSON_EXTRACT(q.context_snapshot,'$.actualResult')),'') AS actualResult,
        x.ticket_state AS ticketState,x.closure_reason AS closureReason,x.coordinator_membership_id AS coordinatorMembershipId,
        x.verifier_user_id AS verifierUserId,verifier.display_name AS verifierName,x.preconditions,x.frequency,x.environment,x.device,
        x.test_version_id AS testVersionId,x.test_version_name AS testVersionName,x.executed_on AS executedOn,
        x.start_on AS startOn,x.due_on AS dueOn,x.estimated_hours AS estimatedHours,x.actual_hours AS actualHours,
        x.test_object AS testObject,x.case_reference AS caseReference,tw.finalized,tw.awaiting_verification AS awaitingVerification,
        tw.legacy_workflow AS legacyWorkflow,w.project_id AS projectId,COALESCE(b.converted_from_qa,FALSE) AS convertedFromQa,
        bl.qa_id AS sourceQaId,linked_qa.item_key AS sourceQaKey,ql.bug_id AS convertedBugId,linked_bug.item_key AS convertedBugKey
        """;

    Actor authorize(long p,String user,boolean write){
        if(p<1)fail(404,"NOT_FOUND","Không tìm thấy dự án.");
        String systemRole=write?identity.lockCurrent(user).getRole():identity.current(user).getRole();
        if(!Set.of("ADMIN","PM","USER").contains(systemRole))fail(403,"FORBIDDEN","Không có quyền mở nội dung Ticket.");
        var project=db.row("SELECT id,code,archived_at AS archivedAt FROM projects WHERE id=?"+(write?" FOR UPDATE":""),p);
        boolean archived=project.get("archivedAt")!=null;
        if(write&&archived)fail(409,"ARCHIVED","Dự án đã lưu trữ.");
        if("ADMIN".equals(systemRole))return new Actor(user,null,true,false,archived);
        var rows=db.rows("SELECT id,project_role AS projectRole FROM project_memberships WHERE project_id=? AND user_id=? AND active=TRUE"+(write?" FOR UPDATE":""),p,user);
        if(rows.isEmpty())fail(404,"NOT_FOUND","Không tìm thấy dự án trong phạm vi được phép.");
        var member=rows.getFirst();String role=String.valueOf(member.get("projectRole"));
        if(!systemRole.equals(role)||!Set.of("PM","USER").contains(role))fail(403,"FORBIDDEN","Membership không cấp quyền xử lý Ticket.");
        return new Actor(user,number(member,"id"),"PM".equals(role),"USER".equals(role),archived);
    }
    private Map<String,Object> feature(long p,long id,boolean lock,boolean active){
        var result=db.row("SELECT id,name,environment,description,archived_at AS archivedAt FROM testing_features WHERE project_id=? AND id=?"+(lock?" FOR UPDATE":""),p,id);
        if(active&&result.get("archivedAt")!=null)fail(409,"ARCHIVED","Đợt kiểm thử đã lưu trữ.");return result;
    }
    private Map<String,Object> source(long p,String user,long f,long d,long row,boolean lock){
        var feature=feature(p,f,lock,true);
        var document=db.row("SELECT id,file_name AS fileName,archived_at AS archivedAt FROM import_batches WHERE project_id=? AND feature_id=? AND id=? AND status='COMMITTED'"+(lock?" FOR UPDATE":""),p,f,d);
        if(document.get("archivedAt")!=null)fail(409,"ARCHIVED","File đã lưu trữ.");
        db.row("SELECT ir.id FROM import_rows ir JOIN test_cases c ON c.project_id=ir.project_id AND c.id=ir.target_case_id WHERE ir.project_id=? AND ir.batch_id=? AND ir.id=? AND c.owning_document_id=? AND c.archived_at IS NULL"+(lock?" FOR UPDATE":""),p,d,row,d);
        var detail=documents.get(p,user,d);
        var selected=detail.rows().stream().filter(value->Objects.equals(value.rowId(),row)).findFirst().orElseThrow(()->new vn.syp.tms.shared.web.BusinessException(404,"NOT_FOUND","Không tìm thấy case trong file này."));
        var result=new LinkedHashMap<String,Object>();result.put("featureId",f);result.put("featureName",feature.get("name"));result.put("documentId",d);result.put("fileName",document.get("fileName"));result.put("rowId",row);
        result.put("featureEnvironment",feature.get("environment"));result.put("featureDescription",feature.get("description"));
        result.put("testCaseId",selected.caseId());result.put("revisionId",selected.revisionId());result.put("caseNo",text(selected.sourceId()).isEmpty()?selected.caseNo():selected.sourceId());
        result.put("title",cell(selected.cells(),detail.columns().getOrDefault("titleVi",2)));result.put("steps",cell(selected.cells(),detail.columns().getOrDefault("stepsVi",4)));result.put("expectedResult",cell(selected.cells(),detail.columns().getOrDefault("expectedVi",5)));
        result.put("preconditions",cell(selected.cells(),detail.columns().getOrDefault("preconditionsVi",3)));
        result.put("testObject",cell(selected.cells(),detail.columns().getOrDefault("titleVi",2)));
        result.put("caseReference",result.get("caseNo"));result.put("resultVersion",selected.resultVersion());result.put("resultStatus",selected.resultStatus());
        var execution=db.row("SELECT cc.test_version_id AS testVersionId,v.name AS testVersionName,cc.environment_id AS environmentId,env.name AS environmentName,e.executed_on AS executedOn FROM import_rows ir LEFT JOIN test_document_result_executions e ON e.project_id=ir.project_id AND e.row_id=ir.id AND e.result_version=ir.result_version LEFT JOIN test_document_case_contexts cc ON cc.project_id=ir.project_id AND cc.row_id=ir.id LEFT JOIN feature_test_versions v ON v.id=cc.test_version_id LEFT JOIN feature_test_environments env ON env.id=cc.environment_id WHERE ir.project_id=? AND ir.id=?"+(lock?" FOR UPDATE":""),p,row);
        result.putAll(execution);if(detail.columns().containsKey("actualResult"))result.put("actualResult",cell(selected.cells(),detail.columns().get("actualResult")));return result;
    }
    private static String cell(List<String> cells,int index){return index>=0&&index<cells.size()?cells.get(index):"";}
    @Transactional(readOnly=true) public Map<String,Object> context(long p,String user,long f,long d,long row){authorize(p,user,false);return source(p,user,f,d,row,false);}

    @Transactional(readOnly=true) public WorkItemDtos.Page<Map<String,Object>> list(long p,String user,FeatureIssueDtos.Filter filter){
        var actor=authorize(p,user,false);
        if(filter.page()<0||filter.page()>100000||filter.size()<1||filter.size()>100||text(filter.keyword()).length()>255)fail(422,"INVALID_FILTER","Bộ lọc hoặc phân trang Ticket không hợp lệ.");
        if(!text(filter.type()).isEmpty()&&!Set.of("BUG","QA").contains(filter.type()))fail(422,"INVALID_ISSUE_TYPE","Chỉ có Bug và QA.");
        if(!text(filter.status()).isEmpty()&&db.count("SELECT COUNT(*) FROM work_item_statuses WHERE code=?",filter.status())!=1)fail(422,"INVALID_FILTER","Trạng thái không hợp lệ.");
        var query=filtered(p,filter);String where=query.sql();var args=new ArrayList<Object>(query.args());
        long total=db.count("SELECT COUNT(*) "+FROM+where,args.toArray());args.add(filter.size());args.add((long)filter.page()*filter.size());
        var rows=db.rows(SELECT+FROM+where+" ORDER BY w.updated_at DESC,w.id DESC LIMIT ? OFFSET ?",args.toArray());rows.forEach(row->capabilities(actor,row));
        return new WorkItemDtos.Page<>(rows,total,filter.page(),filter.size(),(int)((total+filter.size()-1)/filter.size()));
    }
    private record Query(String sql,List<Object> args) {}
    private Query filtered(long p,FeatureIssueDtos.Filter filter){
        String where=" WHERE w.project_id=? AND "+(filter.deleted()?"x.deleted_at IS NOT NULL AND x.monkey=TRUE":"x.deleted_at IS NULL AND f.archived_at IS NULL AND (d.id IS NULL OR d.archived_at IS NULL)")+" AND w.item_type IN ('BUG','QA')";var args=new ArrayList<Object>(List.of(p));
        Long[] ids={filter.featureId(),filter.documentId(),filter.rowId()};String[] fields={"x.feature_id","x.document_id","x.row_id"};
        String original="",linked="";
        for(int i=0;i<ids.length;i++)if(ids[i]!=null){
            if(ids[i]<1)fail(422,"INVALID_FILTER","Phạm vi Ticket không hợp lệ.");
            original+=" AND "+fields[i]+"=?";linked+=" AND l."+fields[i].substring(2)+"=?";
        }
        if(!original.isEmpty()){
            where+=" AND ((1=1"+original+") OR EXISTS (SELECT 1 FROM test_case_ticket_links l WHERE l.project_id=w.project_id AND l.work_item_id=w.id"+linked+"))";
            for(int n=0;n<2;n++)for(Long id:ids)if(id!=null)args.add(id);
        }
        if(!text(filter.type()).isEmpty()){where+=" AND w.item_type=?";args.add(filter.type());}
        if(!text(filter.status()).isEmpty()){where+=" AND w.status_code=?";args.add(filter.status());}
        var search=MultiWordSearch.sql(filter.keyword(),"w.item_key","w.title","w.description","f.name","d.file_name");where+=search.sql();args.addAll(search.args());
        if(!text(filter.column()).isEmpty()){
            if("legacy".equals(filter.column()))where+=" AND x.ticket_state IS NULL";
            else {var column=TicketWorkflow.COLUMNS.stream().filter(c->c.columnId().equals(filter.column())).findFirst().orElseThrow(()->new vn.syp.tms.shared.web.BusinessException(422,"INVALID_FILTER","Cột Ticket không hợp lệ."));where+=" AND x.ticket_state=? AND x.closure_reason <=> ?";args.add(column.state());args.add(column.closureReason());}
        }
        return new Query(where,args);
    }
    @Transactional(readOnly=true) public Map<String,Object> board(long p,String user,FeatureIssueDtos.Filter filter){
        authorize(p,user,false);if(text(filter.keyword()).length()>255||!text(filter.type()).isEmpty()&&!Set.of("BUG","QA").contains(filter.type()))fail(422,"INVALID_FILTER","Bộ lọc không hợp lệ.");
        var query=filtered(p,filter);var groups=db.rows("SELECT x.ticket_state AS state,x.closure_reason AS reason,COUNT(*) AS total "+FROM+query.sql()+" GROUP BY x.ticket_state,x.closure_reason",query.args().toArray());
        var counts=new HashMap<String,Long>();long total=0,legacy=0;
        for(var group:groups){long count=number(group,"total");total+=count;if(group.get("state")==null)legacy+=count;else for(var column:TicketWorkflow.COLUMNS)if(Objects.equals(column.state(),group.get("state"))&&Objects.equals(column.closureReason(),group.get("reason")))counts.put(column.columnId(),count);}
        var columns=TicketWorkflow.COLUMNS.stream().map(c->Map.of("id",c.columnId(),"label",c.label(),"count",counts.getOrDefault(c.columnId(),0L))).toList();return Map.of("columns",columns,"legacyCount",legacy,"totalItems",total);
    }
    Map<String,Object> item(long p,long id,boolean lock){
        return item(p,id,lock,false);
    }
    private Map<String,Object> item(long p,long id,boolean lock,boolean includeDeleted){
        String scope=includeDeleted?"":" AND x.deleted_at IS NULL";
        if(lock)db.row("SELECT w.id,w.lock_version AS version FROM work_items w JOIN work_item_feature_context x ON x.project_id=w.project_id AND x.work_item_id=w.id WHERE w.project_id=? AND w.id=?"+scope+" FOR UPDATE",p,id);
        var result=db.row(SELECT+FROM+" WHERE w.project_id=? AND w.id=?"+scope+" AND w.item_type IN ('BUG','QA')",p,id);
        result.put("milestones",TicketPlanning.milestones(db,p,id));return result;
    }
    void activeContext(long p,Map<String,Object> item){
        feature(p,number(item,"featureId"),true,true);
        if(item.get("documentId") instanceof Number document){var row=db.row("SELECT id,archived_at AS archivedAt FROM import_batches WHERE project_id=? AND feature_id=? AND id=? FOR UPDATE",p,item.get("featureId"),document.longValue());if(row.get("archivedAt")!=null)fail(409,"ARCHIVED","File đã lưu trữ.");}
    }
    private boolean ownMonkey(Actor actor,Map<String,Object> item){return actor.worker()&&Boolean.TRUE.equals(item.get("monkey"))&&actor.user().equals(item.get("createdByUserId"));}
    private boolean owner(Actor actor,Map<String,Object> item){return actor.user().equals(item.get("createdByUserId"));}
    TicketWorkflow.Rights rights(Actor actor,Map<String,Object> item){
        long p=number(item,"projectId");boolean assigned=item.get("assigneeMembershipId") instanceof Number m&&Objects.equals(actor.membership(),m.longValue());
        boolean reviewer=assigned&&responsibilities.hasDuty(p,actor.membership(),"SPEC_REVIEWER");
        boolean coordinator=item.get("coordinatorMembershipId") instanceof Number m&&Objects.equals(actor.membership(),m.longValue())&&responsibilities.hasDuty(p,actor.membership(),"BUG_COORDINATOR");
        return new TicketWorkflow.Rights(actor.manager(),reviewer,coordinator,assigned,actor.user().equals(item.get("verifierUserId")));
    }
    private static String value(Map<String,Object> item,String key){return (String)item.get(key);}
    private List<TicketWorkflow.Transition> transitions(Actor actor,Map<String,Object> item){return TicketWorkflow.allowed(value(item,"type"),value(item,"ticketState"),value(item,"closureReason"),rights(actor,item));}
    private List<Map<String,Object>> statuses(Actor actor,Map<String,Object> item){
        return transitions(actor,item).stream().map(t->Map.<String,Object>of("id",TicketWorkflow.mirror(t),"label",t.label())).toList();
    }
    private void capabilities(Actor actor,Map<String,Object> item){
        Object avatarVersion=item.remove("_assigneeAvatarVersion");
        item.put("assigneeAvatarUrl",avatarVersion instanceof Number&&item.get("assigneeMembershipId") instanceof Number?
            "/api/v1/projects/"+number(item,"projectId")+"/issues/"+number(item,"id")+"/assignee-avatar?membershipId="+number(item,"assigneeMembershipId")+"&v="+avatarVersion:null);
        boolean parentActive=!actor.archived()&&item.get("featureArchivedAt")==null&&item.get("documentArchivedAt")==null;
        boolean deleted=item.get("deletedAt")!=null;
        boolean recoveryAuthority=Boolean.TRUE.equals(item.get("monkey"))&&(actor.manager()||ownMonkey(actor,item));
        item.put("canRestore",deleted&&parentActive&&recoveryAuthority);
        item.put("restoreBlockedReason",!deleted?"":actor.archived()?"Khôi phục dự án tại Quản lý dự án trước.":item.get("featureArchivedAt")!=null?"Khôi phục Đợt kiểm thử tại Danh sách Đợt kiểm thử trước.":!recoveryAuthority?"Chỉ PM/Admin hoặc người tạo Monkey được khôi phục.":"");
        boolean active=parentActive&&!deleted;
        item.remove("featureArchivedAt");item.remove("documentArchivedAt");
        item.put("canEdit",active&&(actor.manager()||owner(actor,item)));item.put("canDelete",active&&Boolean.TRUE.equals(item.get("monkey"))&&(actor.manager()||ownMonkey(actor,item)));
        var rights=rights(actor,item);item.put("canAssign",active&&(actor.manager()||rights.coordinator()));
        item.put("canConvertToBug",active&&"QA".equals(item.get("type"))&&"SPEC_CONFIRM".equals(item.get("ticketState"))&&(actor.manager()||rights.reviewer()));
        item.put("allowedTransitions",active?transitions(actor,item):List.of());
        item.put("boardColumn",item.get("ticketState")==null?"legacy":TicketWorkflow.combination(value(item,"type"),value(item,"ticketState"),value(item,"closureReason")).columnId());
        for(String key:List.of("finalized","awaitingVerification","legacyWorkflow","convertedFromQa")){Object raw=item.get(key);item.put(key,Boolean.TRUE.equals(raw)||raw instanceof Number n&&n.intValue()!=0);}
        var allowed=active?statuses(actor,item):List.of();item.put("allowedStatuses",allowed);item.put("canTransition",!allowed.isEmpty());item.put("canComment",active&&(actor.manager()||actor.worker()));
    }
    Map<String,Object> detail(long p,Actor actor,long id){var result=item(p,id,false);capabilities(actor,result);return result;}
    @Transactional(readOnly=true) public Map<String,Object> get(long p,String user,long id){return detail(p,authorize(p,user,false),id);}

    @Transactional(readOnly=true) public byte[] assigneeAvatar(long p,String user,long id,long membershipId){
        authorize(p,user,false);
        var rows=db.rows("SELECT ap.avatar AS avatar "+FROM+" WHERE w.project_id=? AND w.id=? AND w.assignee_membership_id=? AND x.deleted_at IS NULL AND w.item_type IN ('BUG','QA')",p,id,membershipId);
        if(rows.isEmpty()||!(rows.getFirst().get("avatar") instanceof byte[]))fail(404,"AVATAR_NOT_FOUND","Chưa có ảnh đại diện của người phụ trách hiện tại.");
        return (byte[])rows.getFirst().get("avatar");
    }

    private void validate(String type,Long f,Long d,Long row,boolean monkey,String title,String description,String steps,String expected,String actual,UUID key){
        if((!"BUG".equals(type)&&!"QA".equals(type))||monkey&&!"BUG".equals(type)||f==null||f<1||key==null)fail(422,"INVALID_ISSUE","Ticket cần Đợt kiểm thử, loại Bug/QA và mã yêu cầu hợp lệ.");
        if(monkey&&(d!=null||row!=null))fail(422,"INVALID_CONTEXT","Bug monkey độc lập không được gắn file hoặc case nguồn.");
        if((d==null)!=(row==null)||d!=null&&d<1||row!=null&&row<1)fail(422,"INVALID_CONTEXT","File và case phải được chọn cùng nhau.");
        bounded(title,300,true);bounded(description,20000,"QA".equals(type));bounded(steps,20000,"BUG".equals(type));bounded(expected,20000,"BUG".equals(type));bounded(actual,20000,"BUG".equals(type));
    }
    static void bounded(String value,int max,boolean required){if(text(value).length()>max||required&&text(value).isEmpty())fail(422,"INVALID_ISSUE","Kiểm tra các trường bắt buộc và độ dài nội dung Ticket.");}
    public Map<String,Object> create(long p,String user,FeatureIssueDtos.Create input){
        validate(input.type(),input.featureId(),input.documentId(),input.rowId(),input.monkey(),input.title(),input.description(),input.steps(),input.expectedResult(),input.actualResult(),input.requestKey());
        var actor=authorize(p,user,true);if(!actor.manager()&&!actor.worker())fail(403,"FORBIDDEN","Cần quyền tạo Ticket trong dự án.");
        boolean bug="BUG".equals(input.type());bounded(input.preconditions(),20000,false);bounded(input.frequency(),1000,bug);bounded(input.environment(),1000,bug);bounded(input.device(),1000,bug);
        if(!input.monkey()&&!text(input.manualTestVersion()).isEmpty())fail(422,"INVALID_SOURCE","Version case do server đọc từ nguồn.");bounded(input.manualTestVersion(),255,false);
        feature(p,input.featureId(),true,true);String checksum=db.checksum(input);
        var duplicate=db.rows("SELECT w.id,w.request_checksum AS checksum,x.created_by_user_id AS author FROM work_items w LEFT JOIN work_item_feature_context x ON x.project_id=w.project_id AND x.work_item_id=w.id WHERE w.project_id=? AND w.request_key=? FOR UPDATE",p,input.requestKey().toString());
        if(!duplicate.isEmpty()){var old=duplicate.getFirst();if(!user.equals(old.get("author"))||!checksum.equals(old.get("checksum")))fail(409,"IDEMPOTENCY_CONFLICT","Mã yêu cầu đã dùng cho nội dung hoặc người khác.");return detail(p,actor,number(old,"id"));}
        Map<String,Object> source=input.rowId()==null?Map.of():source(p,user,input.featureId(),input.documentId(),input.rowId(),true);
        if(!bug&&"OK".equals(source.get("resultStatus")))fail(409,"QA_ON_OK_CASE","Không thể tạo QA cho testcase đã OK.");
        if(input.sourceRevisionId()!=null&&!Objects.equals(input.sourceRevisionId(),source.get("revisionId"))||input.sourceResultVersion()!=null&&(!(source.get("resultVersion") instanceof Number revision)||revision.longValue()!=input.sourceResultVersion()))fail(409,"SOURCE_CHANGED","Case hoặc kết quả đã thay đổi. Tải lại nguồn để đối chiếu; giữ bản nháp Ticket.");
        var recipient=responsibilities.assignee(p,input.assigneeMembershipId(),bug?"BUG_COORDINATOR":"SPEC_REVIEWER",true);
        String state=input.ticketState()==null?TicketWorkflow.initial(input.type()):input.ticketState();var target=TicketWorkflow.combination(input.type(),state,input.closureReason());
        if(!state.equals(TicketWorkflow.initial(input.type()))||input.closureReason()!=null){
            if(!TicketWorkflow.initialChoices(input.type(),actor.manager(),Objects.equals(actor.membership(),input.assigneeMembershipId())).contains(target))fail(403,"FORBIDDEN","Không có quyền chọn trạng thái tạo này.");
            bounded(input.description(),20000,true);
        }
        db.update("INSERT INTO project_counters(project_id,counter_code,next_value) VALUES(?,'WORK_ITEM',1) ON DUPLICATE KEY UPDATE next_value=next_value",p);
        long next=db.count("SELECT next_value FROM project_counters WHERE project_id=? AND counter_code='WORK_ITEM' FOR UPDATE",p);
        String key=db.row("SELECT code FROM projects WHERE id=?",p).get("code")+"-"+next;
        long id=db.insert("INSERT INTO work_items(project_id,item_no,item_key,item_type,title,description,status_code,priority_code,created_by,updated_by,created_at,updated_at,request_key,request_checksum) VALUES(?,?,?,?,?,?,'open','MEDIUM',?,?,UTC_TIMESTAMP(6),UTC_TIMESTAMP(6),?,?)",p,next,key,input.type(),text(input.title()),text(input.description()),actor.membership(),actor.membership(),input.requestKey().toString(),checksum);
        db.update("UPDATE project_counters SET next_value=next_value+1 WHERE project_id=? AND counter_code='WORK_ITEM'",p);
        db.update("INSERT INTO work_item_feature_context(project_id,work_item_id,feature_id,document_id,row_id,monkey,created_by_user_id) VALUES(?,?,?,?,?,?,?)",p,id,input.featureId(),input.documentId(),input.rowId(),input.monkey(),user);
        db.update("UPDATE work_items SET status_code=?,assignee_membership_id=? WHERE project_id=? AND id=?",TicketWorkflow.mirror(target),input.assigneeMembershipId(),p,id);
        db.update("UPDATE work_item_feature_context SET ticket_state=?,closure_reason=?,coordinator_membership_id=?,verifier_user_id=?,preconditions=?,frequency=?,environment=?,device=?,test_version_id=?,test_version_name=?,executed_on=?,test_object=?,case_reference=? WHERE project_id=? AND work_item_id=?",state,input.closureReason(),bug?input.assigneeMembershipId():null,user,text(input.preconditions()),text(input.frequency()),text(input.environment()),text(input.device()),source.get("testVersionId"),source.isEmpty()?input.manualTestVersion():source.get("testVersionName"),source.get("executedOn"),source.get("testObject"),source.get("caseReference"),p,id);
        if("BUG".equals(input.type()))db.update("INSERT INTO bug_details(project_id,work_item_id,policy_version,steps,expected_result,actual_result,test_case_id,revision_id,standalone_reason,context_snapshot) VALUES(?,?,'INTERNAL_V1',?,?,?,?,?,?,?)",p,id,text(input.steps()),text(input.expectedResult()),text(input.actualResult()),source.get("testCaseId"),source.get("revisionId"),source.isEmpty()?"Ticket phát hiện trong Đợt kiểm thử":"",db.encode(source));
        else {var qaSource=new LinkedHashMap<String,Object>(source);qaSource.put("steps",text(input.steps()));qaSource.put("expectedResult",text(input.expectedResult()));qaSource.put("actualResult",text(input.actualResult()));db.update("INSERT INTO qa_details(project_id,work_item_id,question,document_id,test_case_id,revision_id,context_snapshot) VALUES(?,?,?,?,?,?,?)",p,id,text(input.description()),input.documentId(),source.get("testCaseId"),source.get("revisionId"),db.encode(qaSource));}
        var result=detail(p,actor,id);record(p,id,user,"CREATE",null,snapshot(result));notifications.notify(p,id,user,List.of(recipient.get("userId").toString()),"Bạn được giao tiếp nhận Ticket.");audit.record(p,user,"WORK_ITEM",id,"CREATE");return result;
    }
    public Map<String,Object> update(long p,String user,long id,FeatureIssueDtos.Update input){
        var actor=authorize(p,user,true);var old=item(p,id,true);activeContext(p,old);version(old,input.expectedVersion());
        if(!actor.manager()&&!owner(actor,old))fail(403,"FORBIDDEN","Chỉ quản lý hoặc người tạo được sửa nội dung.");
        bounded(input.title(),300,true);bounded(input.description(),20000,"QA".equals(old.get("type")));boolean bug="BUG".equals(old.get("type"));
        boolean converted=Boolean.TRUE.equals(old.get("convertedFromQa"))||old.get("convertedFromQa") instanceof Number n&&n.intValue()!=0;
        bounded(input.steps(),20000,bug&&(!converted||!text(value(old,"steps")).isEmpty()));bounded(input.expectedResult(),20000,bug&&(!converted||!text(value(old,"expectedResult")).isEmpty()));bounded(input.actualResult(),20000,bug&&(!converted||!text(value(old,"actualResult")).isEmpty()));
        Object assigned=old.get("assigneeMembershipId"),priority=old.get("priority");
        String recipient=null;
        if(actor.manager()){if(input.assigneeMembershipId()!=null&&!Objects.equals(input.assigneeMembershipId(),assigned)){recipient=responsibilities.assignee(p,input.assigneeMembershipId(),bug?null:"SPEC_REVIEWER",true).get("userId").toString();assigned=input.assigneeMembershipId();}if(input.priority()!=null)priority=input.priority();}
        else if(input.assigneeMembershipId()!=null&&!Objects.equals(input.assigneeMembershipId(),assigned)||input.priority()!=null&&!input.priority().equals(priority))fail(403,"FORBIDDEN","Chỉ PM/Admin được phân công hoặc đổi ưu tiên.");
        if(!Set.of("HIGH","MEDIUM","LOW").contains(priority))fail(422,"INVALID_ISSUE","Mức ưu tiên không hợp lệ.");
        bounded(input.preconditions(),20000,false);bounded(input.frequency(),1000,false);bounded(input.environment(),1000,false);bounded(input.device(),1000,false);
        if(bug&&(input.frequency()!=null&&input.frequency().isBlank()||input.environment()!=null&&input.environment().isBlank()||input.device()!=null&&input.device().isBlank()))fail(422,"INVALID_ISSUE","Bằng chứng Bug không được để trống.");
        int changed=db.update("UPDATE work_items SET title=?,description=?,priority_code=?,assignee_membership_id=?,updated_by=?,updated_at=UTC_TIMESTAMP(6),lock_version=lock_version+1 WHERE project_id=? AND id=? AND lock_version=?",text(input.title()),text(input.description()),priority,assigned,actor.membership(),p,id,input.expectedVersion());if(changed!=1)fail(409,"VERSION_CONFLICT","Ticket đã thay đổi. Tải lại để đối chiếu.");
        if(bug)db.update("UPDATE bug_details SET steps=?,expected_result=?,actual_result=? WHERE project_id=? AND work_item_id=?",text(input.steps()),text(input.expectedResult()),text(input.actualResult()),p,id);
        else db.update("UPDATE qa_details SET question=?,context_snapshot=JSON_SET(context_snapshot,'$.steps',?,'$.expectedResult',?,'$.actualResult',?) WHERE project_id=? AND work_item_id=?",text(input.description()),text(input.steps()),text(input.expectedResult()),text(input.actualResult()),p,id);
        db.update("UPDATE work_item_feature_context SET preconditions=COALESCE(?,preconditions),frequency=COALESCE(?,frequency),environment=COALESCE(?,environment),device=COALESCE(?,device) WHERE project_id=? AND work_item_id=?",input.preconditions(),input.frequency(),input.environment(),input.device(),p,id);
        if(recipient!=null)notifications.notify(p,id,user,List.of(recipient),"Bạn được phân công xử lý Ticket.");
        var result=detail(p,actor,id);var after=snapshot(result);if(!text(input.reason()).isEmpty())after.put("reason",text(input.reason()));record(p,id,user,"UPDATE",snapshot(old),after);audit.record(p,user,"WORK_ITEM",id,"UPDATE");return result;
    }
    public Map<String,Object> transition(long p,String user,long id,FeatureIssueDtos.Status input){
        authorize(p,user,true);var old=item(p,id,true);bounded(input.reason(),1000,true);
        var target=TicketWorkflow.COLUMNS.stream().filter(c->TicketWorkflow.mirror(c).equals(input.status())&&("QA".equals(old.get("type"))==Set.of("spec","unsupported").contains(c.columnId()))).findFirst().orElseThrow(()->new vn.syp.tms.shared.web.BusinessException(422,"INVALID_STATUS","Trạng thái không có ánh xạ Ticket hợp lệ."));
        return action(p,user,id,new FeatureIssueDtos.Action(input.reason(),target.state(),target.closureReason(),null,null,false,input.expectedVersion(),UUID.nameUUIDFromBytes((user+":"+id+":"+input).getBytes(java.nio.charset.StandardCharsets.UTF_8))));
    }
    public Map<String,Object> action(long p,String user,long id,FeatureIssueDtos.Action input){return new TicketCommands(this,db,responsibilities,notifications,audit).execute(p,user,id,input);}
    public void remove(long p,String user,long id,long expectedVersion){
        var actor=authorize(p,user,true);var old=item(p,id,true);activeContext(p,old);version(old,expectedVersion);
        if(!Boolean.TRUE.equals(old.get("monkey"))||!actor.manager()&&!ownMonkey(actor,old))fail(403,"FORBIDDEN","Chỉ PM/Admin hoặc Tester tạo Bug monkey được xóa mềm Bug monkey.");
        db.update("UPDATE work_item_feature_context SET deleted_at=UTC_TIMESTAMP(6) WHERE project_id=? AND work_item_id=?",p,id);bump(p,id,actor);
        record(p,id,user,"DELETE",snapshot(old),Map.of("deleted",true));audit.record(p,user,"WORK_ITEM",id,"ARCHIVE");
    }
    public Map<String,Object> restore(long p,String user,long id,FeatureIssueDtos.Restore input){
        var actor=authorize(p,user,true);var old=item(p,id,true,true);activeContext(p,old);
        if(!Boolean.TRUE.equals(old.get("monkey"))||!actor.manager()&&!ownMonkey(actor,old))fail(403,"FORBIDDEN","Chỉ PM/Admin hoặc người tạo Monkey được khôi phục.");
        String checksum=db.checksum(List.of("MONKEY_RESTORE",id,input));
        var prior=db.rows("SELECT actor_user_id AS actor,request_checksum AS checksum FROM ticket_commands WHERE project_id=? AND work_item_id=? AND request_key=?",p,id,input.requestKey().toString());
        if(!prior.isEmpty()){
            if(!user.equals(prior.getFirst().get("actor"))||!checksum.equals(prior.getFirst().get("checksum")))fail(409,"IDEMPOTENCY_CONFLICT","Mã yêu cầu đã được dùng cho nội dung hoặc người khác.");
            var current=item(p,id,false,true);capabilities(actor,current);return current;
        }
        version(old,input.expectedVersion());if(old.get("deletedAt")==null)fail(409,"NOT_DELETED","Monkey đang hoạt động. Tải lại danh sách.");
        db.update("UPDATE work_item_feature_context SET deleted_at=NULL WHERE project_id=? AND work_item_id=?",p,id);bump(p,id,actor);
        var result=detail(p,actor,id);long history=record(p,id,user,"RESTORE",snapshot(old),snapshot(result));
        db.update("INSERT INTO ticket_commands(project_id,work_item_id,request_key,actor_user_id,request_checksum,history_id,created_at) VALUES(?,?,?,?,?,?,UTC_TIMESTAMP(6))",p,id,input.requestKey().toString(),user,checksum,history);
        audit.record(p,user,"WORK_ITEM",id,"RESTORE");return result;
    }
    private void bump(long p,long id,Actor actor){db.update("UPDATE work_items SET lock_version=lock_version+1,updated_by=?,updated_at=UTC_TIMESTAMP(6) WHERE project_id=? AND id=?",actor.membership(),p,id);}
    Map<String,Object> snapshot(Map<String,Object> item){var value=new LinkedHashMap<String,Object>();for(String key:List.of("id","key","type","title","description","status","priority","assigneeMembershipId","featureId","documentId","rowId","monkey","steps","expectedResult","actualResult","version","ticketState","closureReason","coordinatorMembershipId","verifierUserId","preconditions","frequency","environment","device","testVersionId","testVersionName","executedOn","testObject","caseReference","startOn","dueOn","estimatedHours","actualHours","milestones"))value.put(key,item.get(key));return value;}
    long record(long p,long id,String user,String event,Object before,Object after){return db.insert("INSERT INTO work_item_feature_history(project_id,work_item_id,event_type,before_json,after_json,actor_user_id,created_at) VALUES(?,?,?,?,?,?,UTC_TIMESTAMP(6))",p,id,event,before==null?null:db.encode(before),db.encode(after),user);}
    private static final String HISTORY="SELECT h.id,h.event_type AS eventType,h.before_json AS beforeJson,h.after_json AS afterJson,h.actor_user_id AS actorId,u.display_name AS actorName,h.created_at AS createdAt FROM work_item_feature_history h JOIN identity_users u ON u.id=h.actor_user_id WHERE h.project_id=? AND h.work_item_id=?";
    private void historyAccess(long p,long id){db.row("SELECT work_item_id FROM work_item_feature_context WHERE project_id=? AND work_item_id=?",p,id);}
    private Map<String,Object> decode(Object value){if(value==null)return new LinkedHashMap<>();try{return json.readValue(String.valueOf(value),new TypeReference<LinkedHashMap<String,Object>>(){});}catch(Exception e){throw new IllegalStateException("Invalid saved issue history",e);}}
    private Map<String,Object> publicHistory(Map<String,Object> row){var before=decode(row.remove("beforeJson"));var after=decode(row.remove("afterJson"));after.remove("requestKey");after.remove("requestChecksum");row.put("before",before);row.put("after",after);if(after.containsKey("body"))row.put("body",after.get("body"));if(after.containsKey("reason"))row.put("reason",after.get("reason"));if(after.containsKey("version"))row.put("version",after.get("version"));return row;}
    @Transactional(readOnly=true) public List<Map<String,Object>> history(long p,String user,long id){authorize(p,user,false);historyAccess(p,id);return db.rows(HISTORY+" ORDER BY h.id",p,id).stream().map(this::publicHistory).toList();}
    @Transactional(readOnly=true) public List<Map<String,Object>> comments(long p,String user,long id){authorize(p,user,false);historyAccess(p,id);return db.rows(HISTORY+" AND (h.event_type='COMMENT' OR JSON_EXTRACT(h.after_json,'$.body') IS NOT NULL) ORDER BY h.id",p,id).stream().map(row->{var result=publicHistory(row);result.put("attachments",TicketAttachmentService.metadata(db,p,id,number(row,"id")));return result;}).toList();}
    public Map<String,Object> comment(long p,String user,long id,FeatureIssueDtos.Comment input){
        bounded(input.body(),20000,true);action(p,user,id,new FeatureIssueDtos.Action(input.body(),null,null,null,null,false,input.expectedVersion(),input.requestKey()));
        long history=db.count("SELECT history_id FROM ticket_commands WHERE project_id=? AND work_item_id=? AND request_key=?",p,id,input.requestKey().toString());return publicHistory(db.row(HISTORY+" AND h.id=?",p,id,history));
    }
}
