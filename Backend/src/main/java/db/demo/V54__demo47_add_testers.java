package db.demo;

import java.sql.*;
import java.time.LocalDate;
import java.util.*;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.SingleConnectionDataSource;
import org.springframework.security.crypto.password.Pbkdf2PasswordEncoder;

/** Local demo extension: four testers and 96 explicitly synthetic retest records. */
public class V54__demo47_add_testers extends BaseJavaMigration {
    @Override public void migrate(Context context) throws Exception {
        var c=context.getConnection();boolean own=c.getAutoCommit();
        if(own)c.setAutoCommit(false);
        var savepoint=c.setSavepoint();
        try {
            seed(new JdbcTemplate(new SingleConnectionDataSource(c,true)));
            c.releaseSavepoint(savepoint);if(own)c.commit();
        } catch(Exception e) { if(own)c.rollback();else c.rollback(savepoint);throw e; }
        finally { if(own)c.setAutoCommit(true); }
    }
    void seed(JdbcTemplate db) {
        var projects=db.queryForList("SELECT id FROM projects WHERE code='TMS-DEMO47-02' AND archived_at IS NULL FOR UPDATE");
        if(projects.isEmpty())return;
        long p=((Number)projects.getFirst().get("id")).longValue();
        String actor=db.queryForObject("SELECT u.id FROM identity_users u JOIN project_memberships m ON m.user_id=u.id WHERE m.project_id=? AND u.username='syp.demo47.pm2' AND m.project_role='PM'",String.class,p);
        var features=db.queryForList("SELECT id FROM testing_features WHERE project_id=? AND archived_at IS NULL ORDER BY id FOR UPDATE",p);
        if(features.size()!=3)throw new IllegalStateException("Expected three active DEMO47 photo test cycles");
        // Select only original seeded results, before any user work in December.
        var selected=new ArrayList<Map<String,Object>>();
        for(var feature:features)for(String status:List.of("OK","NG","P")) {
            int count=status.equals("OK")?20:status.equals("NG")?8:4;
            var rows=db.queryForList("""
                SELECT r.id,r.batch_id,r.result_status,r.result_version,a.assignee_membership_id,a.assignee_user_id,
                 x.test_version_id,x.environment_id,b.feature_id,b.lock_version
                FROM import_rows r JOIN import_batches b ON b.project_id=r.project_id AND b.id=r.batch_id
                JOIN test_cases tc ON tc.project_id=r.project_id AND tc.id=r.target_case_id
                JOIN test_document_assignments a ON a.project_id=r.project_id AND a.row_id=r.id
                JOIN test_document_case_contexts x ON x.project_id=r.project_id AND x.row_id=r.id
                WHERE r.project_id=? AND b.feature_id=? AND r.result_status=? AND r.result_updated_at<'2026-12-01'
                 AND b.status='COMMITTED' AND b.archived_at IS NULL AND tc.archived_at IS NULL
                ORDER BY r.id LIMIT ? FOR UPDATE
                """,p,feature.get("id"),status,count);
            if(rows.size()!=count)throw new IllegalStateException("Insufficient untouched demo results; no data overwritten");
            for(int i=0;i<rows.size();i++){rows.get(i).put("tester",i%4);rows.get(i).put("day",LocalDate.of(2026,12,12).minusDays((i/4)*4L));}
            selected.addAll(rows);
        }
        var encoder=Pbkdf2PasswordEncoder.defaultsForSpringSecurity_v5_8();
        var users=new ArrayList<String>();var members=new ArrayList<Long>();
        for(int i=3;i<=6;i++) {
            String username="syp.demo47.tester0"+i,id=UUID.randomUUID().toString();users.add(id);
            // Unique username constraint rejects collisions; never adopt/reset existing accounts.
            db.update("INSERT INTO identity_users(id,username,display_name,password_hash,role_code,enabled,can_create_users,created_at) VALUES(?,?,?,?,'USER',TRUE,FALSE,UTC_TIMESTAMP(6))",id,username,"[DEMO47] tester0"+i+" · USER","{pbkdf2-v5_8}"+encoder.encode("@test1234"));
            db.update("INSERT INTO identity_audit(id,actor_id,subject_id,event_code,request_id,occurred_at) VALUES(?,?,?,'DEMO_SEED','flyway-v54-local',UTC_TIMESTAMP(6))",UUID.randomUUID().toString(),actor,id);
            db.update("INSERT INTO project_memberships(project_id,user_id,project_role,created_at,updated_at) VALUES(?,?,'USER',UTC_TIMESTAMP(6),UTC_TIMESTAMP(6))",p,id);
            long member=db.queryForObject("SELECT id FROM project_memberships WHERE project_id=? AND user_id=?",Long.class,p,id);members.add(member);
            db.update("INSERT INTO project_audit(project_id,actor_id,entity_type,entity_id,action,occurred_at) VALUES(?,?,'MEMBERSHIP',?,'DEMO_SEED',UTC_TIMESTAMP(6))",p,actor,member);
        }
        var documents=new HashSet<Long>();
        for(var row:selected) {
            int index=(int)row.get("tester");String user=users.get(index),key=UUID.randomUUID().toString(),status=(String)row.get("result_status");
            long member=members.get(index),r=((Number)row.get("id")).longValue(),d=((Number)row.get("batch_id")).longValue(),version=((Number)row.get("result_version")).longValue()+1;
            documents.add(d);
            db.update("INSERT IGNORE INTO test_document_owners(project_id,document_id,membership_id) VALUES(?,?,?)",p,d,member);
            db.update("INSERT INTO test_document_assignment_changes(project_id,document_id,row_id,previous_membership_id,new_membership_id,previous_user_id,new_user_id,actor_id,changed_at,document_version,request_key) VALUES(?,?,?,?,?,?,?,?,UTC_TIMESTAMP(6),?,?)",p,d,r,row.get("assignee_membership_id"),member,row.get("assignee_user_id"),user,actor,((Number)row.get("lock_version")).longValue()+1,key);
            db.update("UPDATE test_document_assignments SET assignee_membership_id=?,assignee_user_id=?,latest_tester_membership_id=? WHERE project_id=? AND row_id=?",member,user,member,p,r);
            db.update("UPDATE import_rows SET result_version=?,result_updated_by=?,result_updated_at=UTC_TIMESTAMP(6),result_request_key=? WHERE project_id=? AND id=?",version,user,key,p,r);
            db.update("INSERT INTO project_audit(project_id,actor_id,entity_type,entity_id,action,occurred_at) VALUES(?,?,'TEST_DOCUMENT_ROW',?,?,UTC_TIMESTAMP(6))",p,user,r,"RESULT_"+status+"_"+status);
            long audit=db.queryForObject("SELECT LAST_INSERT_ID()",Long.class);
            db.update("INSERT INTO test_document_result_executions(project_id,feature_id,document_id,row_id,result_version,test_version_id,environment_id,executed_on,audit_id) VALUES(?,?,?,?,?,?,?,?,?)",p,row.get("feature_id"),d,r,version,row.get("test_version_id"),row.get("environment_id"),row.get("day"),audit);
        }
        for(long d:documents)db.update("UPDATE import_batches SET lock_version=lock_version+1 WHERE project_id=? AND id=?",p,d);
    }
}
