package db.demo;

import java.sql.*;
import java.time.LocalDate;
import java.util.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.SingleConnectionDataSource;

/** Local synthetic project data; provenance lives in the migration and project documentation. */
public class V56__field_photo_project_data extends BaseJavaMigration {
    static final int[][] DISTRIBUTION={{8,3,2,1},{16,6,3,1},{28,6,2,1}};
    private static final String[] STATES={"NEW","IN_PROGRESS","WAITING_CONFIRM","CLOSED"};
    private static final String[] LEGACY={"open","progress","recheck","resolved"};
    private static final String[] SUBJECTS={"Danh sách ảnh","Tải ảnh lên","Chú thích ảnh","Bộ lọc công trình","Tìm kiếm ảnh","Sắp xếp theo ngày","Đồng bộ ngoại tuyến","Ảnh thu nhỏ","Xuất báo cáo","Xoay ảnh","Bảng đen điện tử","Thư mục ảnh","Quyền truy cập","Chọn nhiều ảnh","Lưu bản nháp","Xóa ảnh","Đính kèm vị trí","Phóng to ảnh","Đánh dấu ảnh","Thống kê ảnh","Thông báo đồng bộ","Chuyển thư mục","Chia sẻ ảnh","Kiểm tra dung lượng","Thông tin thiết bị","Lịch sử chỉnh sửa","Tải lại danh sách","Chuyển công trình"};
    @Override public void migrate(Context context) throws Exception {
        var c=context.getConnection();boolean own=c.getAutoCommit();if(own)c.setAutoCommit(false);var save=c.setSavepoint();
        try{seed(new JdbcTemplate(new SingleConnectionDataSource(c,true)));c.releaseSavepoint(save);if(own)c.commit();}
        catch(Exception e){if(own)c.rollback();else c.rollback(save);throw e;}
        finally{if(own)c.setAutoCommit(true);}
    }
    void seed(JdbcTemplate db) throws Exception {
        var projects=db.queryForList("SELECT id FROM projects WHERE code='TMS-DEMO47-02' AND archived_at IS NULL FOR UPDATE");
        if(projects.isEmpty())return;
        long p=((Number)projects.getFirst().get("id")).longValue();
        var members=db.queryForList("SELECT u.id,u.username,m.id AS membership FROM identity_users u JOIN project_memberships m ON m.user_id=u.id WHERE m.project_id=?",p);
        var byName=new HashMap<String,Map<String,Object>>();for(var m:members)byName.put((String)m.get("username"),m);
        var pm=Objects.requireNonNull(byName.get("syp.demo47.pm2"));
        var names=Map.of("pm2","Nguyễn Hoàng Nam","tester01","Nguyễn Minh Anh","tester02","Trần Thu Hà","tester03","Lê Ngọc Linh","tester04","Phạm Đức Minh","tester05","Vũ Phương Thảo","tester06","Đỗ Quang Huy","dev01","Trần Anh Tuấn","reviewer","Hoàng Mai Chi","guest2","Bùi Thanh Sơn");
        for(var entry:names.entrySet()){
            var m=Objects.requireNonNull(byName.get("syp.demo47."+entry.getKey()));
            db.update("UPDATE identity_users SET display_name=?,lock_version=lock_version+1 WHERE id=? AND display_name LIKE '[DEMO47]%'",entry.getValue(),m.get("id"));
        }
        var features=db.queryForList("SELECT id,name,selected_environment_id,selected_test_version_id FROM testing_features WHERE project_id=? AND archived_at IS NULL ORDER BY id FOR UPDATE",p);
        if(features.size()!=3)throw new IllegalStateException("Expected three photo testing cycles");
        db.update("UPDATE projects SET code='FIELD-PHOTO',name='Quản lý ảnh công trình',description='Quản lý ảnh hiện trường, ghi chú và báo cáo tiến độ công trình.',updated_by=?,updated_at=UTC_TIMESTAMP(6),lock_version=lock_version+1 WHERE id=?",pm.get("id"),p);
        db.update("UPDATE testing_features SET environment='idec-test1 / idec-test4 · iPad/Tablet',description='Kiểm tra chức năng ảnh công trình, khả năng đồng bộ và tính ổn định trên thiết bị.',lock_version=lock_version+1 WHERE project_id=? AND description LIKE '%DEMO47%'",p);
        db.update("UPDATE feature_test_versions SET name=REPLACE(name,'DEMO47 ','') WHERE project_id=? AND name LIKE 'DEMO47 %'",p);
        db.update("UPDATE work_items SET title=REPLACE(title,'[DEMO] ',''),description=IF(description LIKE '%DEMO47%','Kiểm tra kết quả thực tế và đối chiếu nội dung test case liên quan.',description),lock_version=lock_version+1 WHERE project_id=? AND (title LIKE '%[DEMO]%' OR description LIKE '%DEMO47%')",p);
        db.update("UPDATE work_item_feature_context SET environment=REPLACE(REPLACE(environment,'QA DEMO47','idec-test1'),'UAT DEMO47','idec-test4'),device=REPLACE(device,' giả lập',''),frequency=REPLACE(frequency,' · giả lập',''),test_version_name=REPLACE(test_version_name,'DEMO47 ','') WHERE project_id=?",p);
        db.update("UPDATE bug_details SET actual_result=REPLACE(REPLACE(actual_result,'[DEMO] ',''),'Kết quả giả lập chưa khớp kỳ vọng; dùng để thực hành xử lý và kiểm thử lại.','Kết quả chưa khớp kỳ vọng trong test case.'),steps=REPLACE(steps,'[DEMO] ',''),expected_result=REPLACE(expected_result,'[DEMO] ',''),standalone_reason=REPLACE(standalone_reason,'[DEMO] ','') WHERE project_id=?",p);
        db.update("UPDATE qa_details SET question=REPLACE(question,'[DEMO] ','') WHERE project_id=?",p);
        db.update("UPDATE test_suites SET description='Bộ test case chức năng ảnh công trình' WHERE project_id=? AND description LIKE '%DEMO47%'",p);
        db.update("UPDATE project_notes SET title='Hướng dẫn dự án ảnh công trình',body='Theo dõi tiến độ kiểm thử, phân công và xử lý lỗi của các chức năng ảnh hiện trường. Đối chiếu từng đợt kiểm thử và phiên bản khi ghi kết quả.' WHERE project_id=? AND title LIKE '%DEMO47%'",p);
        db.update("UPDATE project_resources SET name='Sổ tay dự án ảnh công trình' WHERE project_id=? AND name LIKE '%DEMO47%'",p);
        long number=db.queryForObject("SELECT next_value FROM project_counters WHERE project_id=? AND counter_code='WORK_ITEM' FOR UPDATE",Long.class,p);
        var json=new ObjectMapper();int sequence=0;
        for(int f=0;f<features.size();f++){
            var feature=features.get(f);int local=0;
            for(int state=0;state<4;state++)for(int i=0;i<DISTRIBUTION[f][state];i++){
                var reporter=Objects.requireNonNull(byName.get("syp.demo47.tester0"+(3+sequence%4)));
                var assignee=state==0?pm:state==1?byName.get("syp.demo47.dev01"):reporter;
                String subject=SUBJECTS[local%SUBJECTS.length],title=subject+" — "+(local<SUBJECTS.length?"kết quả chưa cập nhật sau thao tác":"hiển thị sai sau khi đổi công trình");
                String key="FIELD-PHOTO-"+number,reason=state==3?"PROCESSED":null;
                var day=LocalDate.of(2026,11,15).plusDays(sequence%28);var time=day.atTime(3+sequence%8,sequence%60);
                db.update("INSERT INTO work_items(project_id,item_no,item_key,item_type,title,description,status_code,priority_code,assignee_membership_id,lock_version,created_by,updated_by,created_at,updated_at,request_key,request_checksum) VALUES(?,?,?,'BUG',?,?,?,?,?,0,?,?,?,?,?,?)",p,number,key,title,"Phát hiện khi kiểm tra "+subject.toLowerCase()+" trong đợt "+feature.get("name")+".",LEGACY[state],sequence%5==0?"HIGH":"MEDIUM",assignee.get("membership"),reporter.get("membership"),pm.get("membership"),time,time,UUID.randomUUID().toString(),"0".repeat(64));
                long id=db.queryForObject("SELECT LAST_INSERT_ID()",Long.class);
                db.update("INSERT INTO work_item_feature_context(project_id,work_item_id,feature_id,monkey,created_by_user_id,ticket_state,closure_reason,coordinator_membership_id,verifier_user_id,preconditions,frequency,environment,device,executed_on,test_object) VALUES(?,?,?,TRUE,?,?,?,?,?,?,?,?,?,?,?)",p,id,feature.get("id"),reporter.get("id"),STATES[state],reason,pm.get("membership"),reporter.get("id"),"Đã đăng nhập và chọn công trình có ảnh.","3/3","idec-test1","iPad / iPadOS 18",day,subject);
                db.update("INSERT INTO bug_details(project_id,work_item_id,policy_version,steps,expected_result,actual_result,standalone_reason,context_snapshot) VALUES(?,?,'INTERNAL_V1',?,?,?,?,?)",p,id,"1. Mở công trình.\n2. Thực hiện thao tác "+subject.toLowerCase()+".\n3. Kiểm tra nội dung sau thao tác.","Nội dung được cập nhật chính xác và đồng nhất sau thao tác.","Nội dung hiển thị vẫn giữ giá trị trước thao tác; cần tải lại màn hình.","Phát hiện trong kiểm thử khám phá chức năng ảnh công trình.",json.writeValueAsString(Map.of("featureId",feature.get("id"),"testObject",subject,"executedOn",day.toString())));
                var snapshot=new LinkedHashMap<String,Object>();snapshot.put("key",key);snapshot.put("title",title);snapshot.put("type","BUG");snapshot.put("ticketState",STATES[state]);snapshot.put("closureReason",reason);snapshot.put("assigneeMembershipId",assignee.get("membership"));
                db.update("INSERT INTO work_item_feature_history(project_id,work_item_id,event_type,after_json,actor_user_id,created_at) VALUES(?,?,'CREATE',?,?,?)",p,id,json.writeValueAsString(snapshot),reporter.get("id"),time);
                db.update("INSERT INTO project_audit(project_id,actor_id,entity_type,entity_id,action,occurred_at) VALUES(?,?,'WORK_ITEM',?,'DEMO_SEED',UTC_TIMESTAMP(6))",p,pm.get("id"),id);
                number++;sequence++;local++;
            }
        }
        db.update("UPDATE project_counters SET next_value=? WHERE project_id=? AND counter_code='WORK_ITEM'",number,p);
        db.update("INSERT INTO project_audit(project_id,actor_id,entity_type,entity_id,action,occurred_at) VALUES(?,?,'PROJECT',?,'UPDATE',UTC_TIMESTAMP(6))",p,pm.get("id"),p);
    }
}
