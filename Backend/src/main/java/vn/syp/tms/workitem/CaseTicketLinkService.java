package vn.syp.tms.workitem;

import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.syp.tms.project.ProjectAudit;
import static vn.syp.tms.workitem.WorkItemStore.*;

@Service @Transactional
public class CaseTicketLinkService {
    private final WorkItemStore db;
    private final FeatureIssueService issues;
    private final ProjectAudit audit;
    public CaseTicketLinkService(WorkItemStore db,FeatureIssueService issues,ProjectAudit audit){this.db=db;this.issues=issues;this.audit=audit;}

    private void scope(long p,long f,long d,long row,boolean lock){
        var context=db.row("""
            SELECT f.archived_at AS featureArchived,d.archived_at AS documentArchived,c.archived_at AS caseArchived
            FROM testing_features f JOIN import_batches d ON d.project_id=f.project_id AND d.feature_id=f.id
            JOIN import_rows r ON r.project_id=d.project_id AND r.batch_id=d.id
            JOIN test_cases c ON c.project_id=r.project_id AND c.id=r.target_case_id AND c.owning_document_id=d.id
            WHERE f.project_id=? AND f.id=? AND d.id=? AND r.id=? AND d.status='COMMITTED'
            """+(lock?" FOR UPDATE":""),p,f,d,row);
        if(context.values().stream().anyMatch(Objects::nonNull))fail(409,"ARCHIVED","Đợt kiểm thử, file hoặc testcase đã lưu trữ.");
    }

    @Transactional(readOnly=true)
    public Map<String,Object> list(long p,String actor,long f,long d,long row,int page,int size){
        issues.authorize(p,actor,false);scope(p,f,d,row,false);
        var result=issues.list(p,actor,new FeatureIssueDtos.Filter(page,size,f,d,row,"","",""));
        var linked=db.rows("""
            SELECT w.id,tw.finalized FROM test_case_ticket_links l
            JOIN work_items w ON w.project_id=l.project_id AND w.id=l.work_item_id
            JOIN work_item_feature_context x ON x.project_id=w.project_id AND x.work_item_id=w.id
            JOIN testing_features f ON f.project_id=x.project_id AND f.id=x.feature_id
            LEFT JOIN import_batches d ON d.project_id=x.project_id AND d.id=x.document_id
            JOIN ticket_workflow_metrics tw ON tw.project_id=w.project_id AND tw.work_item_id=w.id
            WHERE l.project_id=? AND l.feature_id=? AND l.document_id=? AND l.row_id=?
              AND x.deleted_at IS NULL AND f.archived_at IS NULL AND (d.id IS NULL OR d.archived_at IS NULL)
              AND w.item_type IN ('BUG','QA') ORDER BY w.id
            """,p,f,d,row);
        long open=linked.stream().filter(item->!Boolean.TRUE.equals(item.get("finalized"))&&!(item.get("finalized") instanceof Number n&&n.intValue()!=0)).count();
        return Map.of("items",result.items(),"totalItems",result.totalItems(),"page",result.page(),"size",result.size(),"totalPages",result.totalPages(),"openItems",open,"linkedIds",linked.stream().map(item->number(item,"id")).toList(),"caseResultStatus",db.row("SELECT result_status FROM import_rows WHERE project_id=? AND id=?",p,row).get("result_status"));
    }

    public Map<String,Object> add(long p,String actor,FeatureIssueDtos.LinkCases input){
        issues.authorize(p,actor,true);
        scope(p,input.featureId(),input.documentId(),input.rowId(),true);
        // Project lock serializes additive writes, avoiding lost choices and duplicate audit entries.
        var ids=new TreeSet<>(input.ticketIds());
        boolean ok=db.count("SELECT COUNT(*) FROM import_rows WHERE project_id=? AND id=? AND result_status='OK'",p,input.rowId())>0;
        for(long id:ids){
            var ticket=issues.item(p,id,true);issues.activeContext(p,ticket);
            if(ok&&"QA".equals(ticket.get("type"))&&!TicketWorkflow.finalized((String)ticket.get("ticketState"),(String)ticket.get("closureReason")))
                fail(409,"QA_ON_OK_CASE","Không thể gắn QA chưa kết thúc vào testcase đã OK.");
        }
        for(long id:ids){
            if(db.count("SELECT COUNT(*) FROM test_case_ticket_links WHERE project_id=? AND row_id=? AND work_item_id=?",p,input.rowId(),id)>0)continue;
            db.update("INSERT INTO test_case_ticket_associations(project_id,feature_id,document_id,row_id,work_item_id,created_by) VALUES(?,?,?,?,?,?)",p,input.featureId(),input.documentId(),input.rowId(),id,actor);
            issues.record(p,id,actor,"LINK_CASE",null,Map.of("featureId",input.featureId(),"documentId",input.documentId(),"rowId",input.rowId()));
            audit.record(p,actor,"WORK_ITEM",id,"LINK_CASE");
        }
        return list(p,actor,input.featureId(),input.documentId(),input.rowId(),0,20);
    }
}
