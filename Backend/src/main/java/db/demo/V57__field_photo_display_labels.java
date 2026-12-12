package db.demo;

import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.SingleConnectionDataSource;

/** Continue the requested display-name cleanup without rewriting audit history. */
public class V57__field_photo_display_labels extends BaseJavaMigration {
    @Override public void migrate(Context context) throws Exception {
        var c=context.getConnection();boolean own=c.getAutoCommit();if(own)c.setAutoCommit(false);var save=c.setSavepoint();
        try {
            var db=new JdbcTemplate(new SingleConnectionDataSource(c,true));
            var projects=db.queryForList("SELECT p.id FROM projects p WHERE p.code='FIELD-PHOTO' AND EXISTS(SELECT 1 FROM project_memberships m JOIN identity_users u ON u.id=m.user_id WHERE m.project_id=p.id AND u.username='syp.demo47.pm2') FOR UPDATE");
            if(!projects.isEmpty()){
                Object p=projects.getFirst().get("id");
                db.update("UPDATE work_items SET item_key=REPLACE(item_key,'TMS-DEMO47-02-','FIELD-PHOTO-') WHERE project_id=? AND item_key LIKE 'TMS-DEMO47-02-%'",p);
                db.update("UPDATE milestones SET code='FIELD-PHOTO-RELEASE',name='Bàn giao ứng dụng ảnh công trình' WHERE project_id=? AND code='DEMO47-RELEASE'",p);
                db.update("UPDATE project_resources SET code='FIELD-PHOTO-GUIDE' WHERE project_id=? AND code='DEMO47-GUIDE'",p);
                db.update("UPDATE resource_revisions SET content_html=REPLACE(content_html,'DEMO47','ảnh công trình') WHERE project_id=? AND content_html LIKE '%DEMO47%'",p);
                db.update("UPDATE project_management_reports SET title=REPLACE(title,'Báo cáo mẫu DEMO47','Báo cáo kiểm thử ảnh công trình'),published_title=REPLACE(published_title,'Báo cáo mẫu DEMO47','Báo cáo kiểm thử ảnh công trình'),markdown=REPLACE(markdown,'DEMO47','ảnh công trình'),published_markdown=REPLACE(published_markdown,'DEMO47','ảnh công trình') WHERE project_id=? AND title='Báo cáo mẫu DEMO47'",p);
                db.update("UPDATE bug_details SET context_snapshot=REPLACE(REPLACE(context_snapshot,'DEMO47 ',''),'[DEMO] ','') WHERE project_id=? AND (context_snapshot LIKE '%DEMO47%' OR context_snapshot LIKE '%[DEMO]%')",p);
                db.update("UPDATE qa_details SET context_snapshot=REPLACE(REPLACE(context_snapshot,'DEMO47 ',''),'[DEMO] ','') WHERE project_id=? AND (context_snapshot LIKE '%DEMO47%' OR context_snapshot LIKE '%[DEMO]%')",p);
            }
            c.releaseSavepoint(save);if(own)c.commit();
        }catch(Exception e){if(own)c.rollback();else c.rollback(save);throw e;}
        finally{if(own)c.setAutoCommit(true);}
    }
}
