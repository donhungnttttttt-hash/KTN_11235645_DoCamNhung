package db.demo;

import java.util.*;
import java.util.regex.*;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.SingleConnectionDataSource;

/** Presentation cleanup of the existing local seed data. IDs, credentials and audit history stay intact. */
public class V58__project_product_codes extends BaseJavaMigration {
    record Rename(String oldCode,String code,String name) {}
    static final List<Rename> RENAMES=List.of(
        new Rename("SYP-DEMO-20","S+ Classic","Quản lý công trình trên iPad"),
        new Rename("SYP-DEMO-WEB-20","SPP Web","Cổng công trình trực tuyến"),
        new Rename("SYP-LAB-22-IOS","S+ iOS","Ứng dụng công trình iOS"),
        new Rename("SYP-LAB-22-TABLET","SPP Tablet","Quản lý công trình trên tablet"),
        new Rename("SYP-LAB-22-PHONE","SPP Mobile","Quản lý công trình trên điện thoại"),
        new Rename("TMS-DEMO34-MOBILE","SPP","SpiderPlus Mobile"),
        new Rename("TMS-DEMO34-WEB","SPP Admin","Cổng quản trị công trình"),
        new Rename("TMS-DEMO47-01","S+ Drawing","Quản lý bản vẽ"),
        new Rename("FIELD-PHOTO","S+","Quản lý ảnh công trình"),
        new Rename("TMS-DEMO47-03","S+ Docs","Quản lý tài liệu"),
        new Rename("TMS-DEMO47-04","S+ Checklist","Kiểm tra và bàn giao"),
        new Rename("TMS-DEMO47-05","S+ Core","Chức năng dùng chung"));
    private static final Pattern BADGE=Pattern.compile("(?i)\\[demo\\d*]\\s*");
    private static final Pattern MARKER=Pattern.compile("(?i)(?<![a-z0-9_.@])demo\\d*(?![a-z0-9_.@])");
    record Fields(String table,String id,String columns) {}
    private static final List<Fields> FIELDS=List.of(
        new Fields("categories","id","code,name"),
        new Fields("devices","id","code,name"),
        new Fields("environments","id","code,name,description"),
        new Fields("milestones","id","code,name"),
        new Fields("test_cycles","id","code,name"),
        new Fields("test_suites","id","code,name,description"),
        new Fields("testing_features","id","name,environment,description"),
        new Fields("feature_test_versions","id","name"),
        new Fields("feature_test_environments","id","name"),
        new Fields("work_items","id","item_key,title,description"),
        new Fields("work_item_feature_context","work_item_id","preconditions,frequency,environment,device,test_version_name,test_object,case_reference"),
        new Fields("bug_details","work_item_id","steps,expected_result,actual_result,standalone_reason,context_snapshot"),
        new Fields("qa_details","work_item_id","question,context_snapshot"),
        new Fields("project_notes","id","title,body"),
        new Fields("project_resources","id","code,name"),
        new Fields("resource_revisions","id","content_html"),
        new Fields("project_management_reports","id","title,markdown,published_title,published_markdown"),
        new Fields("work_item_comments","id","body"),
        new Fields("qa_answers","id","body"),
        new Fields("qa_confirmations","id","body"),
        new Fields("ticket_notifications","id","message"),
        new Fields("project_health_notifications","id","message"));

    @Override public void migrate(Context context) throws Exception {
        var c=context.getConnection();boolean own=c.getAutoCommit();if(own)c.setAutoCommit(false);var save=c.setSavepoint();
        try{rename(new JdbcTemplate(new SingleConnectionDataSource(c,true)));c.releaseSavepoint(save);if(own)c.commit();}
        catch(Exception e){if(own)c.rollback();else c.rollback(save);throw e;}
        finally{if(own)c.setAutoCommit(true);}
    }

    void rename(JdbcTemplate db) {
        var targets=new LinkedHashMap<Rename,Map<String,Object>>();
        for(var change:RENAMES){
            var rows=db.queryForList("SELECT * FROM projects WHERE code=? FOR UPDATE",change.oldCode());
            if(rows.isEmpty())continue;
            var p=rows.getFirst();
            if(!db.queryForList("SELECT id FROM projects WHERE code=? AND id<>?",change.code(),p.get("id")).isEmpty())
                throw new IllegalStateException("Product project code already exists: "+change.code());
            targets.put(change,p);
        }
        if(targets.isEmpty())return;
        for(var entry:targets.entrySet()){
            var change=entry.getKey();var project=entry.getValue();var id=project.get("id");
            db.update("UPDATE projects SET code=?,name=?,description=?,lock_version=lock_version+1,updated_at=UTC_TIMESTAMP(6) WHERE id=?",
                change.code(),"["+change.code()+"] "+change.name(),cleanText((String)project.get("description"),change.code()),id);
            for(var fields:FIELDS){
                String currentOnly=fields.table().equals("resource_revisions")?" AND id IN (SELECT current_revision_id FROM project_resources WHERE project_id=?)":"";
                var rows=db.queryForList("SELECT * FROM "+fields.table()+" WHERE project_id=?"+currentOnly+" FOR UPDATE",currentOnly.isEmpty()?new Object[]{id}:new Object[]{id,id});
                for(var row:rows)updateRow(db,fields,row,id,change.code());
            }
            db.update("INSERT INTO project_audit(project_id,actor_id,entity_type,entity_id,action,occurred_at) VALUES(?,?,'PROJECT',?,'UPDATE',UTC_TIMESTAMP(6))",id,project.get("created_by"),id);
        }
        for(var user:db.queryForList("SELECT id,display_name FROM identity_users WHERE LOWER(display_name) LIKE '%demo%' FOR UPDATE")){
            String old=(String)user.get("display_name"),name=cleanDisplayName(old);
            if(!Objects.equals(old,name))db.update("UPDATE identity_users SET display_name=?,lock_version=lock_version+1 WHERE id=?",name,user.get("id"));
        }
        // These are explicitly synthetic inventory identifiers from the existing local datasets.
        for(var asset:db.queryForList("SELECT * FROM device_assets WHERE asset_code LIKE 'SYP-DEMO-%' OR asset_code LIKE 'SYP-LAB-22-%' OR asset_code LIKE 'TMS-DEMO34-%' OR asset_code LIKE 'TMS-DEMO47-%' FOR UPDATE")){
            var sets=new ArrayList<String>();var args=new ArrayList<Object>();
            for(String column:List.of("asset_code","serial","model","notes")){
                String old=(String)asset.get(column),value=cleanText(old,"SPP");
                if(old!=null&&old.toLowerCase(Locale.ROOT).contains("demo")&&column.equals("asset_code"))value="SPP-DEVICE-"+asset.get("id");
                if(old!=null&&old.toLowerCase(Locale.ROOT).contains("demo")&&column.equals("serial"))value="SPP-SN-"+asset.get("id");
                if(!Objects.equals(old,value)){sets.add(column+"=?");args.add(value);}
            }
            if(!sets.isEmpty()){sets.add("lock_version=lock_version+1");args.add(asset.get("id"));db.update("UPDATE device_assets SET "+String.join(",",sets)+" WHERE id=?",args.toArray());}
        }
    }

    private static void updateRow(JdbcTemplate db,Fields fields,Map<String,Object> row,Object project,String code) {
        var sets=new ArrayList<String>();var args=new ArrayList<Object>();
        for(String column:fields.columns().split(",")){
            String old=(String)row.get(column),value=cleanText(old,code);
            if(!Objects.equals(old,value)){sets.add(column+"=?");args.add(value);}
        }
        if(sets.isEmpty())return;
        if(fields.table().equals("project_management_reports")&&row.get("published_version") instanceof Number published&&row.get("lock_version") instanceof Number version&&published.longValue()==version.longValue()){
            sets.add("published_version=?");args.add(published.longValue()+1);
        }
        if(row.containsKey("lock_version"))sets.add("lock_version=lock_version+1");
        args.add(project);args.add(row.get(fields.id()));
        db.update("UPDATE "+fields.table()+" SET "+String.join(",",sets)+" WHERE project_id=? AND "+fields.id()+"=?",args.toArray());
    }

    static String cleanText(String value,String code) {
        if(value==null)return null;
        String result=value;
        // Replace complete project aliases first, including references from other projects.
        for(var change:RENAMES)result=result.replace(change.oldCode(),change.code());
        result=result.replace("TMS-DEMO47-02","S+");
        result=BADGE.matcher(result).replaceAll("");
        return MARKER.matcher(result).replaceAll(Matcher.quoteReplacement(code));
    }
    static String cleanDisplayName(String name) {
        String clean=BADGE.matcher(name).replaceAll("");
        return clean.replaceFirst("(?i)^demo\\d*\\s*[·—-]?\\s*","").trim();
    }
}
