package vn.syp.tms.testcase;

import vn.syp.tms.feature.CaseExecutionContextService;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.*;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.syp.tms.project.ProjectService;
import vn.syp.tms.shared.web.BusinessException;

/** Member-visible documents are COMMITTED imports, never private or expired previews. */
@Service
@Transactional(readOnly=true)
public class TestDocumentService {
    private final JdbcTemplate jdbc;
    private final ProjectService projects;
    private final ObjectMapper json;
    public TestDocumentService(JdbcTemplate jdbc, ProjectService projects, ObjectMapper json) {
        this.jdbc=jdbc; this.projects=projects; this.json=json;
    }
    // Projection deliberately excludes the source BLOB from file listings.
    private static final String SUMMARY = """
        SELECT b.id,b.project_id,b.file_name,COALESCE(b.sheet_name,'TestCases') sheet_name,
            b.mapping_version,b.total_rows,b.created_at,
            COALESCE((SELECT MAX(r.created_at) FROM import_rows ir JOIN test_cases c ON c.project_id=ir.project_id AND c.id=ir.target_case_id
                JOIN test_case_revisions r ON r.project_id=c.project_id AND r.id=c.current_revision_id
                WHERE ir.project_id=b.project_id AND ir.batch_id=b.id AND r.created_at>b.committed_at),b.committed_at,b.created_at) updated_at,
            COALESCE((SELECT u.display_name FROM import_rows ir JOIN test_cases c ON c.project_id=ir.project_id AND c.id=ir.target_case_id
                JOIN test_case_revisions r ON r.project_id=c.project_id AND r.id=c.current_revision_id
                LEFT JOIN project_memberships m ON m.project_id=r.project_id AND m.id=r.created_by JOIN identity_users u ON u.id=COALESCE(r.created_by_user_id,m.user_id)
                WHERE ir.project_id=b.project_id AND ir.batch_id=b.id AND r.created_at>b.committed_at ORDER BY r.created_at DESC,r.id DESC LIMIT 1),actor.display_name) updated_by,
            (b.source_workbook IS NOT NULL) has_source_file,
            (SELECT COUNT(*) FROM import_rows ir WHERE ir.project_id=b.project_id AND ir.batch_id=b.id AND ir.target_case_id IS NOT NULL) case_count
        FROM import_batches b JOIN identity_users actor ON actor.id=b.imported_by
        WHERE b.project_id=? AND b.status='COMMITTED'
        """;

    public TestDocumentDtos.Page list(Long projectId, String actor, int page, int size, String keyword) {
        projects.requireReadAccess(projectId,actor);
        if (page<0 || page>100000 || size<1 || size>100 || keyword.length()>255) throw invalidSearch();
        String term="%"+keyword.toLowerCase(Locale.ROOT).replace("!","!!").replace("%","!%").replace("_","!_")+"%";
        String filter=" AND LOWER(b.file_name) LIKE ? ESCAPE '!'";
        long count=Objects.requireNonNull(jdbc.queryForObject("SELECT COUNT(*) FROM import_batches b WHERE b.project_id=? AND b.status='COMMITTED'"+filter,Long.class,projectId,term));
        var items=jdbc.query(SUMMARY+filter+" ORDER BY b.id DESC LIMIT ? OFFSET ?",this::summary,projectId,term,size,(long)page*size);
        return new TestDocumentDtos.Page(withCounts(projectId,items),count,page,size,(int)((count+size-1)/size));
    }

    public TestDocumentDtos.Detail get(Long projectId, String actor, Long id) {
        projects.requireReadAccess(projectId,actor);
        var summary=summary(projectId,id);
        return detail(summary);
    }

    @Transactional
    public TestDocumentDtos.Result updateResult(Long projectId,String actor,Long id,Long rowId,TestDocumentDtos.UpdateResult input) {
        var archived=jdbc.query("SELECT archived_at IS NOT NULL FROM projects WHERE id=? FOR UPDATE",(rs,n)->rs.getBoolean(1),projectId);
        if(archived.isEmpty()) throw notFound();
        projects.requireWorkspaceAccess(projectId,actor);
        projects.requireMembership(projectId,actor);
        if(archived.getFirst()) throw new BusinessException(409,"ARCHIVED","Dự án đã được lưu trữ.");
        var values=jdbc.query("""
            SELECT ir.result_status,ir.result_version,ir.result_request_key,ir.result_updated_by,
                c.archived_at IS NOT NULL archived,b.feature_id
            FROM import_rows ir JOIN import_batches b ON b.project_id=ir.project_id AND b.id=ir.batch_id
            JOIN test_cases c ON c.project_id=ir.project_id AND c.id=ir.target_case_id
            WHERE ir.project_id=? AND ir.batch_id=? AND ir.id=? AND b.status='COMMITTED' FOR UPDATE
            """,(rs,n)->new ResultState(rs.getString(1),rs.getLong(2),rs.getString(3),rs.getString(4),rs.getBoolean(5),(Long)rs.getObject(6)),projectId,id,rowId);
        if(values.isEmpty()) throw notFound();
        var previous=values.getFirst();
        if(previous.archived()) throw new BusinessException(409,"ARCHIVED","Test case đã được lưu trữ.");
        if(input.testVersionId()!=null&&input.executedOn()==null)throw new BusinessException(422,"INVALID_EXECUTION_CONTEXT","Chọn đủ version test và ngày thực hiện.");
        if(input.testVersionId()!=null&&(previous.featureId()==null||jdbc.queryForList("SELECT id FROM feature_test_versions WHERE project_id=? AND feature_id=? AND id=?",projectId,previous.featureId(),input.testVersionId()).isEmpty()))
            throw new BusinessException(422,"INVALID_TEST_VERSION","Version test không thuộc Đợt kiểm thử của case.");
        if(Objects.equals(previous.requestKey(),input.requestKey()) && Objects.equals(previous.actor(),actor)
                && previous.status().equals(input.status()) && previous.version()==input.expectedVersion()+1) {
            var snapshots=jdbc.queryForList("SELECT test_version_id,environment_id,executed_on FROM test_document_result_executions WHERE project_id=? AND row_id=? AND result_version=?",projectId,rowId,previous.version());
            var snapshot=snapshots.isEmpty()?Map.<String,Object>of():snapshots.getFirst();
            if((input.testVersionId()!=null&&!Objects.equals(snapshot.get("test_version_id"),input.testVersionId()))
                    ||(input.environmentId()!=null&&!Objects.equals(snapshot.get("environment_id"),input.environmentId()))
                    ||(input.executedOn()!=null&&!input.executedOn().toString().equals(Objects.toString(snapshot.get("executed_on"),""))))
                throw new BusinessException(409,"DOCUMENT_RESULT_CONFLICT","Yêu cầu đã được lưu với thông tin khác.");
            var saved=result(projectId,rowId);
            return saved;
        }
        if(previous.version()!=input.expectedVersion()) throw new BusinessException(409,"DOCUMENT_RESULT_CONFLICT","Kết quả đã được người khác cập nhật. Hãy tải lại bảng trước khi sửa tiếp.");
        if("OK".equals(input.status()))CaseResultRules.requireNoOpenQa(jdbc,projectId,rowId);
        var contexts=new CaseExecutionContextService(jdbc,json);
        Long effectiveVersion=input.testVersionId(),effectiveEnvironment=input.environmentId();
        var date=input.executedOn();
        if(previous.featureId()!=null){
            contexts.lock(projectId,previous.featureId(),id,rowId);var current=contexts.read(projectId,rowId);contexts.check(current,input.expectedContextVersion());
            contexts.validateSelection(projectId,previous.featureId(),"version",effectiveVersion,current.get("testVersionId"));
            contexts.validateSelection(projectId,previous.featureId(),"environment",effectiveEnvironment,current.get("environmentId"));
            if(effectiveVersion==null)effectiveVersion=(Long)current.get("testVersionId");
            if(effectiveEnvironment==null)effectiveEnvironment=(Long)current.get("environmentId");
            if(!Objects.equals(effectiveVersion,current.get("testVersionId"))||!Objects.equals(effectiveEnvironment,current.get("environmentId")))contexts.save(projectId,rowId,effectiveEnvironment,effectiveVersion);
            if(date==null&&(effectiveVersion!=null||effectiveEnvironment!=null))date=java.time.LocalDate.now(java.time.ZoneId.of("Asia/Ho_Chi_Minh"));
        }
        jdbc.update("""
            UPDATE import_rows SET result_status=?,result_version=result_version+1,result_updated_at=UTC_TIMESTAMP(6),
                result_updated_by=?,result_request_key=? WHERE project_id=? AND batch_id=? AND id=?
            """,input.status(),actor,input.requestKey(),projectId,id,rowId);
        var auditKey=new org.springframework.jdbc.support.GeneratedKeyHolder();
        jdbc.update(connection->{var statement=connection.prepareStatement("INSERT INTO project_audit (project_id,actor_id,entity_type,entity_id,action,occurred_at) VALUES (?,?,'TEST_DOCUMENT_ROW',?,?,UTC_TIMESTAMP(6))",java.sql.Statement.RETURN_GENERATED_KEYS);
            statement.setLong(1,projectId);statement.setString(2,actor);statement.setLong(3,rowId);statement.setString(4,"RESULT_"+previous.status()+"_"+input.status());return statement;},auditKey);
        if(previous.featureId()!=null&&date!=null)jdbc.update("INSERT INTO test_document_result_executions(project_id,feature_id,document_id,row_id,result_version,test_version_id,executed_on,audit_id,environment_id) VALUES(?,?,?,?,?,?,?,?,?)",
                projectId,previous.featureId(),id,rowId,previous.version()+1,effectiveVersion,date,Objects.requireNonNull(auditKey.getKey()).longValue(),effectiveEnvironment);
        return result(projectId,rowId);
    }
    private record ResultState(String status,long version,String requestKey,String actor,boolean archived,Long featureId) {}
    private TestDocumentDtos.Result result(Long projectId,Long rowId) {
        return jdbc.query("""
            SELECT ir.id,ir.result_status,ir.result_version,ir.result_updated_at,u.display_name,
                IF(c.row_id IS NULL,e.test_version_id,c.test_version_id),v.name,e.executed_on,
                IF(c.row_id IS NULL,e.environment_id,c.environment_id),env.name,c.context_version
            FROM import_rows ir LEFT JOIN identity_users u ON u.id=ir.result_updated_by
            LEFT JOIN test_document_result_executions e ON e.project_id=ir.project_id AND e.row_id=ir.id AND e.result_version=ir.result_version
            LEFT JOIN test_document_case_contexts c ON c.project_id=ir.project_id AND c.row_id=ir.id
            LEFT JOIN feature_test_versions v ON v.id=IF(c.row_id IS NULL,e.test_version_id,c.test_version_id)
            LEFT JOIN feature_test_environments env ON env.id=IF(c.row_id IS NULL,e.environment_id,c.environment_id)
            WHERE ir.project_id=? AND ir.id=?
            """,
                (rs,n)->new TestDocumentDtos.Result(rs.getLong(1),rs.getString(2),rs.getLong(3),rs.getTimestamp(4).toInstant(),rs.getString(5),(Long)rs.getObject(6),rs.getString(7),rs.getDate(8)==null?null:rs.getDate(8).toLocalDate(),null,(Long)rs.getObject(9),rs.getString(10),(Long)rs.getObject(11)),projectId,rowId).getFirst();
    }
    public List<TestDocumentDtos.Change> resultHistory(Long projectId,String actor,Long id,Long rowId,long before) {
        projects.requireReadAccess(projectId,actor);
        if(before<0) throw invalidSearch();
        Long count=jdbc.queryForObject("SELECT COUNT(*) FROM import_rows ir JOIN import_batches b ON b.project_id=ir.project_id AND b.id=ir.batch_id WHERE ir.project_id=? AND ir.batch_id=? AND ir.id=? AND b.status='COMMITTED' AND ir.target_case_id IS NOT NULL",Long.class,projectId,id,rowId);
        if(count==null || count==0) throw notFound();
        return jdbc.query("""
            SELECT a.id,a.action,a.occurred_at,u.display_name,v.name,e.executed_on,env.name,h.before_json,h.response_json FROM project_audit a JOIN identity_users u ON u.id=a.actor_id
            LEFT JOIN test_document_result_executions e ON e.audit_id=a.id LEFT JOIN feature_test_versions v ON v.id=e.test_version_id LEFT JOIN feature_test_environments env ON env.id=e.environment_id LEFT JOIN test_document_context_changes h ON h.audit_id=a.id
            WHERE a.project_id=? AND a.entity_type='TEST_DOCUMENT_ROW' AND a.entity_id=? AND (?=0 OR a.id<?)
            ORDER BY a.id DESC LIMIT 50
            """,(rs,n)->{boolean context="CASE_CONTEXT_UPDATED".equals(rs.getString(2));var parts=rs.getString(2).split("_",3);var reader=new CaseExecutionContextService(jdbc,json);return new TestDocumentDtos.Change(rs.getLong(1),context?null:parts[1],context?null:parts[2],rs.getTimestamp(3).toInstant(),rs.getString(4),rs.getString(5),rs.getDate(6)==null?null:rs.getDate(6).toLocalDate(),rs.getString(7),context?"CONTEXT":"STATUS",context?reader.decode(rs.getString(8)):null,context?reader.decode(rs.getString(9)):null);},projectId,rowId,before,before);
    }
    private BusinessException notFound() { return new BusinessException(404,"NOT_FOUND","Không tìm thấy dòng test trong tài liệu."); }

    public TestDocumentDtos.Download export(Long projectId, String actor, Long id, boolean original) {
        projects.requireReadAccess(projectId,actor);
        var summary=summary(projectId,id);
        byte[] source=source(projectId,id);
        if (original) {
            if (source==null) throw new BusinessException(404,"SOURCE_FILE_UNAVAILABLE","Tài liệu cũ không lưu tệp gốc; hãy dùng Xuất Excel.");
            return new TestDocumentDtos.Download(summary.fileName(),source);
        }
        var detail=detail(summary,source);
        if(Boolean.TRUE.equals(jdbc.queryForObject("SELECT feature_id IS NOT NULL FROM import_batches WHERE project_id=? AND id=?",Boolean.class,projectId,id)))
            return featureExport(summary,detail);
        List<String> exportHeaders=new ArrayList<>(detail.headers());
        if(!detail.secondTests().isEmpty())exportHeaders.addAll(List.of("Người test lần 2","Ghi chú 2","Đợt test lần 2","Kết quả lần 2"));
        byte[] result=DocumentWorkbook.export(source,summary.sheetName(),exportHeaders,detail.rows().stream().map(row->{
            List<String> cells=new ArrayList<>(row.cells());
            if(!detail.secondTests().isEmpty()) {
                var assignment=detail.secondTests().stream().filter(t->((Number)t.get("rowId")).longValue()==row.rowId()).findFirst().orElse(Map.of());
                for(String key:List.of("assigneeName","note","cycleName","resultCode"))cells.add(String.valueOf(assignment.getOrDefault(key,"")));
            }
            return new DocumentWorkbook.RowCells(row.rowNumber(),cells);
        }).toList());
        return new TestDocumentDtos.Download(summary.fileName(),result);
    }

    private TestDocumentDtos.Download featureExport(TestDocumentDtos.Summary summary,TestDocumentDtos.Detail detail) {
        var executions=new HashMap<Long,Map<String,Object>>();
        for(var e:jdbc.queryForList("SELECT ir.id AS row_id,v.name,env.name AS environment_name,e.executed_on FROM import_rows ir LEFT JOIN test_document_case_contexts c ON c.project_id=ir.project_id AND c.row_id=ir.id LEFT JOIN feature_test_versions v ON v.id=c.test_version_id LEFT JOIN feature_test_environments env ON env.id=c.environment_id LEFT JOIN test_document_result_executions e ON e.project_id=ir.project_id AND e.row_id=ir.id AND e.result_version=ir.result_version WHERE ir.project_id=? AND ir.batch_id=?",summary.projectId(),summary.id()))executions.put(((Number)e.get("row_id")).longValue(),e);
        var names=new HashMap<Long,String>();
        for(var assignment:jdbc.queryForList("SELECT a.row_id,f.display_name AS first_name FROM test_document_assignments a LEFT JOIN identity_users f ON f.id=a.first_tester_user_id WHERE a.project_id=? AND a.document_id=?",summary.projectId(),summary.id()))
            names.put(((Number)assignment.get("row_id")).longValue(),Objects.toString(assignment.get("first_name"),""));
        var issues=new HashMap<Long,List<String>>();var openCounts=new HashMap<Long,Integer>();
        for(var issue:jdbc.queryForList("SELECT l.row_id,w.item_key,w.title,tw.finalized FROM test_case_ticket_links l JOIN work_item_feature_context x ON x.project_id=l.project_id AND x.work_item_id=l.work_item_id JOIN work_items w ON w.project_id=x.project_id AND w.id=x.work_item_id JOIN testing_features f ON f.project_id=x.project_id AND f.id=x.feature_id LEFT JOIN import_batches d ON d.project_id=x.project_id AND d.id=x.document_id JOIN ticket_workflow_metrics tw ON tw.project_id=w.project_id AND tw.work_item_id=w.id WHERE l.project_id=? AND l.document_id=? AND x.deleted_at IS NULL AND f.archived_at IS NULL AND (d.id IS NULL OR d.archived_at IS NULL) AND w.item_type IN ('BUG','QA') ORDER BY w.id",summary.projectId(),summary.id())){
            long rowId=((Number)issue.get("row_id")).longValue();
            issues.computeIfAbsent(rowId,key->new ArrayList<>()).add(issue.get("item_key")+" · "+issue.get("title"));
            if(!Boolean.TRUE.equals(issue.get("finalized"))&&!(issue.get("finalized") instanceof Number n&&n.intValue()!=0))openCounts.merge(rowId,1,Integer::sum);
        }
        var rows=detail.rows().stream().map(row->{
            var cells=FeatureWorkbookExport.content(detail,row);
            var execution=executions.getOrDefault(row.rowId(),Map.of());String version=Objects.toString(execution.get("name"),""),date=Objects.toString(execution.get("executed_on"),"");
            var metadata=new ArrayList<String>();String environment=Objects.toString(execution.get("environment_name"),"");if(!environment.isEmpty())metadata.add("Môi trường: "+environment);if(!version.isEmpty())metadata.add("Version: "+version);if(!date.isEmpty())metadata.add("Ngày thực hiện: "+date);cells.add(String.join("\n",metadata));
            cells.add(resultLabel(row.resultStatus()));
            var linked=issues.getOrDefault(row.rowId(),List.of());cells.add("Ticket chưa kết thúc ("+openCounts.getOrDefault(row.rowId(),0)+")"+(linked.isEmpty()?"":"\n"+String.join("\n",linked)));
            cells.add(names.getOrDefault(row.rowId(),""));
            return cells;
        }).toList();
        return new TestDocumentDtos.Download(summary.fileName(),FeatureWorkbookExport.write(summary.sheetName(),rows));
    }

    private TestDocumentDtos.Summary summary(Long projectId,Long id) {
        var items=jdbc.query(SUMMARY+" AND b.id=?",this::summary,projectId,id);
        if(items.isEmpty()) throw new BusinessException(404,"NOT_FOUND","Không tìm thấy tài liệu test trong dự án.");
        return withCounts(projectId,items).getFirst();
    }
    private TestDocumentDtos.Summary summary(ResultSet rs,int index) throws SQLException {
        return new TestDocumentDtos.Summary(rs.getLong("id"),rs.getLong("project_id"),rs.getString("file_name"),rs.getString("sheet_name"),
                TestCaseWorkbook.CUSTOMER.equals(rs.getString("mapping_version"))?TestCaseWorkbook.CUSTOMER:TestCaseWorkbook.INTERNAL,
                rs.getInt("total_rows"),rs.getInt("case_count"),rs.getTimestamp("created_at").toInstant(),rs.getTimestamp("updated_at").toInstant(),
                rs.getString("updated_by"),rs.getBoolean("has_source_file"),Map.of(),Map.of());
    }
    private List<TestDocumentDtos.Summary> withCounts(Long projectId,List<TestDocumentDtos.Summary> items) {
        if(items.isEmpty()) return items;
        Map<Long,Map<String,Long>> counts=new HashMap<>();
        Map<Long,Map<String,Long>> results=new HashMap<>();
        Map<Long,java.time.Instant> updated=new HashMap<>();
        Map<Long,Long> updatedRows=new HashMap<>();
        Map<Long,String> actors=new HashMap<>();
        List<Object> args=new ArrayList<>(); args.add(projectId); items.forEach(s->args.add(s.id()));
        String placeholders=String.join(",",Collections.nCopies(items.size(),"?"));
        // Aggregate without sorting large JSON values; use the row ID to break timestamp ties explicitly.
        jdbc.query("SELECT ir.id,ir.batch_id,ir.raw_data_json,ir.result_status,ir.result_updated_at,u.display_name FROM import_rows ir LEFT JOIN identity_users u ON u.id=ir.result_updated_by WHERE ir.project_id=? AND ir.target_case_id IS NOT NULL AND ir.batch_id IN ("+placeholders+")",(org.springframework.jdbc.core.RowCallbackHandler)rs->{
            long batch=rs.getLong("batch_id");
            results.computeIfAbsent(batch,key->new LinkedHashMap<>()).merge(rs.getString("result_status"),1L,(current,increment)->current+increment);
            var at=rs.getTimestamp("result_updated_at");
            if(at!=null && (updated.get(batch)==null || at.toInstant().isAfter(updated.get(batch))
                    || at.toInstant().equals(updated.get(batch)) && rs.getLong("id")>updatedRows.getOrDefault(batch,0L))) {
                updated.put(batch,at.toInstant());actors.put(batch,rs.getString("display_name"));
                updatedRows.put(batch,rs.getLong("id"));
            }
            var data=readRow(rs.getString("raw_data_json"));
            if(data.sourceCells()!=null) {
                var columns=data.sourceColumns()==null?CustomerWorkbook.columns(CustomerWorkbook.HEADERS):data.sourceColumns();
                if(columns.containsKey("result"))
                    counts.computeIfAbsent(rs.getLong("batch_id"),key->new LinkedHashMap<>()).merge(outcome(CustomerWorkbook.cell(data.sourceCells(),columns,"result")),1L,(a,b)->a+b);
            }
        },args.toArray());
        jdbc.query("SELECT ir.batch_id,a.occurred_at,u.display_name FROM project_audit a JOIN import_rows ir ON ir.project_id=a.project_id AND ir.id=a.entity_id JOIN identity_users u ON u.id=a.actor_id WHERE a.project_id=? AND ir.batch_id IN ("+placeholders+") AND a.entity_type IN ('TEST_DOCUMENT_CELL','TEST_DOCUMENT_RETEST') ORDER BY a.id",(org.springframework.jdbc.core.RowCallbackHandler)rs->{
            long batch=rs.getLong(1);var at=rs.getTimestamp(2).toInstant();
            if(updated.get(batch)==null || at.isAfter(updated.get(batch))){updated.put(batch,at);actors.put(batch,rs.getString(3));}
        },args.toArray());
        return items.stream().map(s->{
            boolean newer=updated.containsKey(s.id()) && updated.get(s.id()).isAfter(s.updatedAt());
            return new TestDocumentDtos.Summary(s.id(),s.projectId(),s.fileName(),s.sheetName(),s.format(),s.totalRows(),s.caseCount(),s.createdAt(),newer?updated.get(s.id()):s.updatedAt(),newer?actors.get(s.id()):s.updatedBy(),s.hasSourceFile(),counts.getOrDefault(s.id(),Map.of()),results.getOrDefault(s.id(),Map.of()));
        }).toList();
    }
    static String outcome(String value) {
        return switch (value.trim().toUpperCase(Locale.ROOT)) {
            case "OK" -> "OK";
            case "FIXED", "FIX" -> "Fixed";
            case "NG" -> "NG";
            case "PENDING", "P" -> "Pending";
            case "NA" -> "NA";
            case "", "-" -> "-";
            default -> "OTHER";
        };
    }
    private TestDocumentDtos.Detail detail(TestDocumentDtos.Summary summary) { return detail(summary,source(summary.projectId(),summary.id())); }
    private TestDocumentDtos.Detail detail(TestDocumentDtos.Summary summary,byte[] source) {
        boolean customer=TestCaseWorkbook.CUSTOMER.equals(summary.format());
        boolean feature=Boolean.TRUE.equals(jdbc.queryForObject("SELECT feature_id IS NOT NULL FROM import_batches WHERE project_id=? AND id=?",Boolean.class,summary.projectId(),summary.id()));
        List<String> headers=new ArrayList<>(headers(source,summary.sheetName(),customer,feature));
        int sourceWidth=headers.size();
        var sourceColumns=customer?CustomerWorkbook.columns(headers,feature):Map.of("sourceId",0);
        var columns=new LinkedHashMap<>(sourceColumns);
        if(feature){
            if(!customer){
                String[] internal={"sourceId","suiteCode","titleVi","preconditionsVi","stepsVi","expectedVi","titleJp","preconditionsJp","stepsJp","expectedJp","sourceReference"};
                for(int i=0;i<internal.length;i++)columns.put(internal[i],i);
            }
            String[] fields={"sourceNo","titleVi","preconditionsVi","stepsVi","viewpoint","confirmation","expectedVi","designNote"};
            String[] labels={"No","Đối tượng test","Điều kiện tiên quyết","Các bước test","Quan điểm test","Hạng mục xác nhận","Kết quả mong đợi","Ghi chú thiết kế"};
            // Append deterministically: existing source/edit coordinates never move.
            for(int i=0;i<fields.length;i++)if(!columns.containsKey(fields[i])){columns.put(fields[i],headers.size());headers.add(labels[i]);}
        }
        Map<Long,Map<Integer,String>> edits=new HashMap<>();
        Map<Long,Map<Integer,Long>> versions=new HashMap<>();
        jdbc.query("SELECT e.row_id,e.column_index,e.cell_value,e.lock_version FROM test_document_cell_edits e JOIN import_rows ir ON ir.project_id=e.project_id AND ir.id=e.row_id WHERE ir.project_id=? AND ir.batch_id=?",(org.springframework.jdbc.core.RowCallbackHandler)rs->{
            edits.computeIfAbsent(rs.getLong(1),key->new HashMap<>()).put(rs.getInt(2),rs.getString(3));
            versions.computeIfAbsent(rs.getLong(1),key->new HashMap<>()).put(rs.getInt(2),rs.getLong(4));
        },summary.projectId(),summary.id());
        var rows=jdbc.query("""
            SELECT ir.id row_id,ir.result_status,ir.result_version,ir.result_updated_at,u.display_name result_updated_by,
                ir.source_row_number,ir.source_case_key,ir.suite_code,ir.raw_data_json,c.id case_id,c.case_no,c.current_revision_id,
                c.archived_at,r.approved_at,r.title_vi,r.preconditions_vi,r.steps_vi,r.expected_vi,
                r.title_jp,r.preconditions_jp,r.steps_jp,r.expected_jp,r.source_reference
            FROM import_rows ir JOIN test_cases c ON c.project_id=ir.project_id AND c.id=ir.target_case_id
            JOIN test_case_revisions r ON r.project_id=c.project_id AND r.id=c.current_revision_id
            LEFT JOIN identity_users u ON u.id=ir.result_updated_by
            WHERE ir.project_id=? AND ir.batch_id=?
            """,(rs,n)->{
            var input=readRow(rs.getString("raw_data_json"));
            List<String> original=customer ? input.sourceCells() : internalCells(input);
            if(original==null || original.size()!=sourceWidth) throw corrupt();
            List<String> cells=new ArrayList<>(original);
            if(customer) {
                cells=CustomerWorkbook.currentCells(input,sourceColumns,Map.of("titleVi",text(rs,"title_vi"),"preconditionsVi",text(rs,"preconditions_vi"),
                        "stepsVi",text(rs,"steps_vi"),"expectedVi",text(rs,"expected_vi"),"sourceReference",text(rs,"source_reference")));
            } else {
                String sourceKey=text(rs,"source_case_key");
                cells.set(0,sourceKey.isBlank()?text(rs,"case_no"):sourceKey); cells.set(1,text(rs,"suite_code"));
                String[] fields={"title_vi","preconditions_vi","steps_vi","expected_vi","title_jp","preconditions_jp","steps_jp","expected_jp","source_reference"};
                for(int i=0;i<fields.length;i++) cells.set(i+2,text(rs,fields[i]));
            }
            while(cells.size()<headers.size())cells.add("");
            if(feature && columns.get("preconditionsVi")>=sourceWidth)cells.set(columns.get("preconditionsVi"),text(rs,"preconditions_vi"));
            if(columns.containsKey("result")) cells.set(columns.get("result"),resultLabel(rs.getString("result_status")));
            for(var edit:edits.getOrDefault(rs.getLong("row_id"),Map.of()).entrySet()) {
                if(edit.getKey()<cells.size())cells.set(edit.getKey(),edit.getValue());
            }
            var updatedAt=rs.getTimestamp("result_updated_at");
            return new TestDocumentDtos.Row(rs.getInt("source_row_number"),rs.getString("source_case_key"),rs.getLong("case_id"),rs.getString("case_no"),rs.getLong("current_revision_id"),
                    rs.getTimestamp("approved_at")!=null,rs.getTimestamp("archived_at")!=null,List.copyOf(cells),List.copyOf(original),
                    rs.getLong("row_id"),rs.getString("result_status"),rs.getLong("result_version"),updatedAt==null?null:updatedAt.toInstant(),rs.getString("result_updated_by"));
        },summary.projectId(),summary.id());
        // Source row numbers are unique per workbook. Sort the returned references instead of SQL text payloads.
        rows.sort(Comparator.comparingInt(row->Objects.requireNonNull(row).rowNumber()));
        var secondTests=jdbc.queryForList("""
            SELECT t.row_id AS rowId,t.run_item_id AS runItemId,t.note,t.lock_version AS version,
                r.lock_version AS runVersion,r.cycle_id AS cycleId,r.configuration_id AS configurationId,
                r.assignee_membership_id AS assigneeMembershipId,u.display_name AS assigneeName,
                c.name AS cycleName,c.status_code AS cycleStatus,c.lock_version AS cycleVersion,
                e.name AS environmentName,d.name AS deviceName,COALESCE(a.result_code,'NOT_RUN') AS resultCode
            FROM test_document_retests t JOIN import_rows ir ON ir.project_id=t.project_id AND ir.id=t.row_id
            JOIN run_items r ON r.project_id=t.project_id AND r.id=t.run_item_id
            JOIN project_memberships m ON m.project_id=r.project_id AND m.id=r.assignee_membership_id
            JOIN identity_users u ON u.id=m.user_id JOIN test_cycles c ON c.project_id=r.project_id AND c.id=r.cycle_id
            JOIN cycle_configurations cf ON cf.project_id=r.project_id AND cf.id=r.configuration_id
            JOIN environments e ON e.project_id=cf.project_id AND e.id=cf.environment_id
            JOIN devices d ON d.project_id=cf.project_id AND d.id=cf.device_id
            LEFT JOIN execution_attempts a ON a.project_id=r.project_id AND a.id=r.latest_attempt_id
            WHERE ir.project_id=? AND ir.batch_id=? ORDER BY ir.source_row_number
            """,summary.projectId(),summary.id());
        return new TestDocumentDtos.Detail(summary,headers,rows,columns,versions,secondTests);
    }
    private byte[] source(Long projectId,Long id) {
        var values=jdbc.query("SELECT source_workbook FROM import_batches WHERE project_id=? AND id=? AND status='COMMITTED'",(rs,n)->rs.getBytes(1),projectId,id);
        return values.isEmpty()?null:values.getFirst();
    }
    private List<String> headers(byte[] source,String sheetName,boolean customer,boolean feature) {
        if(source==null) return customer?CustomerWorkbook.HEADERS:TestCaseWorkbook.HEADERS;
        try(var book=new XSSFWorkbook(new ByteArrayInputStream(source))) {
            var sheet=book.getSheet(sheetName); if(sheet==null || sheet.getRow(0)==null) throw corrupt();
            if(customer) {
                return CustomerWorkbook.headers(sheet,feature);
            }
            List<String> result=new ArrayList<>();
            for(int c=0;c<(customer?14:11);c++) result.add(CustomerWorkbook.value(sheet.getRow(0).getCell(c),1));
            return List.copyOf(result);
        } catch(IOException e) { throw corrupt(); }
    }
    private TestCaseDtos.ImportRowInput readRow(String data) {
        try { return json.readValue(data,TestCaseDtos.ImportRowInput.class); }
        catch(com.fasterxml.jackson.core.JsonProcessingException e) { throw corrupt(); }
    }
    private static List<String> internalCells(TestCaseDtos.ImportRowInput r) {
        return java.util.stream.Stream.of(r.caseNo(),r.suiteCode(),r.titleVi(),r.preconditionsVi(),r.stepsVi(),r.expectedVi(),r.titleJp(),r.preconditionsJp(),r.stepsJp(),r.expectedJp(),r.sourceReference()).map(v->v==null?"":v).toList();
    }
    private static String text(ResultSet rs,String column) throws SQLException { String value=rs.getString(column); return value==null?"":value; }
    static String resultLabel(String status) { return switch(status) { case "UNEXECUTED" -> "Unexecuted"; case "FIXED" -> "Fixed"; default -> status; }; }
    private BusinessException corrupt() { return new BusinessException(409,"DOCUMENT_DATA_INVALID","Dữ liệu tài liệu không còn hợp lệ; liên hệ PM để kiểm tra bản nhập."); }
    private BusinessException invalidSearch() { return new BusinessException(422,"INVALID_SEARCH","Tham số tìm kiếm tài liệu không hợp lệ."); }
}
