package db.demo;

import java.util.*;
import java.util.regex.*;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.SingleConnectionDataSource;

public class V59__project_label_punctuation extends BaseJavaMigration {
    private static final Pattern MARKER=Pattern.compile("(?i)(?<![a-z0-9_.@])demo\\d*(?![a-z0-9_@]|\\.[a-z0-9])");
    static String cleanLabel(String text,String code) {return text==null?null:MARKER.matcher(text).replaceAll(Matcher.quoteReplacement(code));}
    @Override public void migrate(Context context) throws Exception {
        var c=context.getConnection();boolean own=c.getAutoCommit();if(own)c.setAutoCommit(false);var save=c.setSavepoint();
        try{
            var db=new JdbcTemplate(new SingleConnectionDataSource(c,true));
            for(var change:V58__project_product_codes.RENAMES){
                for(var project:db.queryForList("SELECT id,description FROM projects WHERE code=? FOR UPDATE",change.code())){
                    var id=project.get("id");String oldDescription=(String)project.get("description"),description=cleanLabel(oldDescription,change.code());
                    if(!Objects.equals(oldDescription,description))db.update("UPDATE projects SET description=?,lock_version=lock_version+1 WHERE id=?",description,id);
                    for(var fields:List.of(
                        new V58__project_product_codes.Fields("bug_details","work_item_id","actual_result,context_snapshot"),
                        new V58__project_product_codes.Fields("qa_details","work_item_id","context_snapshot"),
                        new V58__project_product_codes.Fields("project_management_reports","id","markdown,published_markdown"))){
                        for(var row:db.queryForList("SELECT * FROM "+fields.table()+" WHERE project_id=? FOR UPDATE",id)){
                            var sets=new ArrayList<String>();var args=new ArrayList<Object>();
                            for(String column:fields.columns().split(",")){
                                String old=(String)row.get(column),value=cleanLabel(old,change.code());
                                if(!Objects.equals(old,value)){sets.add(column+"=?");args.add(value);}
                            }
                            if(sets.isEmpty())continue;
                            if(row.get("published_version") instanceof Number published&&row.get("lock_version") instanceof Number version&&published.longValue()==version.longValue()){
                                sets.add("published_version=?");args.add(published.longValue()+1);
                            }
                            if(row.containsKey("lock_version"))sets.add("lock_version=lock_version+1");
                            args.add(id);args.add(row.get(fields.id()));
                            db.update("UPDATE "+fields.table()+" SET "+String.join(",",sets)+" WHERE project_id=? AND "+fields.id()+"=?",args.toArray());
                        }
                    }
                }
            }
            c.releaseSavepoint(save);if(own)c.commit();
        }catch(Exception e){if(own)c.rollback();else c.rollback(save);throw e;}
        finally{if(own)c.setAutoCommit(true);}
    }
}
