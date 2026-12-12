package vn.syp.tms.reporting;

import java.time.*;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.syp.tms.identity.IdentityService;
import vn.syp.tms.project.ProjectService;
import vn.syp.tms.workitem.WorkItemStore;

@Service
@Transactional(readOnly=true)
public class TestAnalyticsService {
    private final WorkItemStore db;
    private final ProjectService projects;
    private final IdentityService identity;
    public TestAnalyticsService(WorkItemStore db,ProjectService projects,IdentityService identity) {
        this.db=db;this.projects=projects;this.identity=identity;
    }
    private static final String CASE_SCOPE="""
        FROM import_rows r JOIN import_batches b ON b.project_id=r.project_id AND b.id=r.batch_id
        JOIN testing_features f ON f.project_id=b.project_id AND f.id=b.feature_id
        JOIN test_cases c ON c.project_id=r.project_id AND c.id=r.target_case_id
        """;
    private static final String ACTIVE=" b.status='COMMITTED' AND b.archived_at IS NULL AND f.archived_at IS NULL AND c.archived_at IS NULL ";
    public Map<String,Object> read(long project,String actor,Long feature,LocalDate from,LocalDate to) {
        String role=identity.current(actor).getRole();
        if("GUEST".equals(role))WorkItemStore.fail(403,"FORBIDDEN","Dashboard dành cho thành viên nội bộ.");
        if("USER".equals(role))projects.requireMembership(project,actor);else projects.requireReportingAccess(project,actor);
        validateRange(from,to);
        if(feature!=null)db.row("SELECT id FROM testing_features WHERE project_id=? AND id=? AND archived_at IS NULL",project,feature);
        String scope=feature==null?"":" AND f.id=?";
        var args=new ArrayList<Object>();args.add(project);if(feature!=null)args.add(feature);
        var eventArgs=new ArrayList<Object>();eventArgs.add(to.plusDays(1).atStartOfDay().minusHours(7));eventArgs.addAll(args);eventArgs.add(from);eventArgs.add(to);
        var events=db.rows("""
            SELECT audit.actor_id AS actorId,COALESCE(u.display_name,audit.actor_id) AS actorName,r.id AS rowId,
            SUBSTRING_INDEX(audit.action,'_',-1) AS status,
            DATE_FORMAT(COALESCE(execution.executed_on,DATE(DATE_ADD(audit.occurred_at,INTERVAL 7 HOUR))),'%Y-%m-%d') AS day,
            EXISTS(SELECT 1 FROM test_case_ticket_links link JOIN work_items w ON w.project_id=link.project_id AND w.id=link.work_item_id
              JOIN work_item_feature_context x ON x.project_id=w.project_id AND x.work_item_id=w.id
              WHERE link.project_id=r.project_id AND link.row_id=r.id AND w.item_type='BUG' AND x.deleted_at IS NULL AND w.created_at<?) AS hasBug
            """+CASE_SCOPE+"""
            JOIN project_audit audit ON audit.project_id=r.project_id AND audit.entity_type='TEST_DOCUMENT_ROW' AND audit.entity_id=r.id AND audit.action LIKE 'RESULT_%'
            LEFT JOIN test_document_result_executions execution ON execution.audit_id=audit.id AND execution.project_id=audit.project_id
            LEFT JOIN identity_users u ON u.id=audit.actor_id
            WHERE r.project_id=? AND
            """+ACTIVE+scope+" AND COALESCE(execution.executed_on,DATE(DATE_ADD(audit.occurred_at,INTERVAL 7 HOUR))) BETWEEN ? AND ? ORDER BY audit.occurred_at,audit.id",eventArgs.toArray());
        var historyArgs=new ArrayList<Object>(args);historyArgs.add(from.atStartOfDay().minusHours(7));historyArgs.add(to.plusDays(1).atStartOfDay().minusHours(7));
        var bugDays=db.rows("""
            SELECT DATE_FORMAT(DATE_ADD(w.created_at,INTERVAL 7 HOUR),'%Y-%m-%d') AS day,COUNT(*) AS bugs
            FROM work_items w JOIN work_item_feature_context x ON x.project_id=w.project_id AND x.work_item_id=w.id
            JOIN testing_features f ON f.project_id=x.project_id AND f.id=x.feature_id
            LEFT JOIN import_batches b ON b.project_id=x.project_id AND b.id=x.document_id
            WHERE w.project_id=? AND w.item_type='BUG' AND x.deleted_at IS NULL AND f.archived_at IS NULL
            AND (b.id IS NULL OR b.archived_at IS NULL)
            """+scope+" AND w.created_at>=? AND w.created_at<? GROUP BY day ORDER BY day",historyArgs.toArray());
        var history=db.rows("""
            SELECT h.id,h.work_item_id AS ticketId,w.title,w.item_no AS ticketNo,h.created_at AS occurredAt,
            h.actor_user_id AS actorId,COALESCE(u.display_name,h.actor_user_id) AS actorName,
            JSON_UNQUOTE(JSON_EXTRACT(h.before_json,'$.ticketState')) AS beforeState,
            JSON_UNQUOTE(JSON_EXTRACT(h.before_json,'$.closureReason')) AS beforeReason,
            JSON_UNQUOTE(JSON_EXTRACT(h.before_json,'$.verifierUserId')) AS verifierId,
            JSON_UNQUOTE(JSON_EXTRACT(h.after_json,'$.ticketState')) AS afterState
            FROM work_item_feature_history h JOIN work_items w ON w.project_id=h.project_id AND w.id=h.work_item_id
            JOIN work_item_feature_context x ON x.project_id=w.project_id AND x.work_item_id=w.id
            JOIN testing_features f ON f.project_id=x.project_id AND f.id=x.feature_id
            LEFT JOIN import_batches b ON b.project_id=x.project_id AND b.id=x.document_id
            LEFT JOIN identity_users u ON u.id=h.actor_user_id
            WHERE h.project_id=? AND w.item_type='BUG' AND x.deleted_at IS NULL AND f.archived_at IS NULL
            AND (b.id IS NULL OR b.archived_at IS NULL) AND h.event_type='TICKET_ACTION'
            """+scope+" AND h.created_at>=? AND h.created_at<? ORDER BY h.created_at DESC,h.id DESC",historyArgs.toArray());
        var returned=new ArrayList<Map<String,Object>>();
        for(var h:history){String kind=returnKind((String)h.get("beforeState"),(String)h.get("beforeReason"),(String)h.get("afterState"),(String)h.get("actorId"),(String)h.get("verifierId"));if(kind!=null){h.put("kind",kind);returned.add(h);}}
        return Map.of("activity",activity(events),"trend",trend(events,bugDays),"returns",returned,"from",from,"to",to,"timeZone","Asia/Ho_Chi_Minh");
    }
    static void validateRange(LocalDate from,LocalDate to) {
        if(from==null||to==null||to.isBefore(from)||from.getYear()<1000||to.getYear()>9998)WorkItemStore.fail(422,"INVALID_ANALYTICS_RANGE","Chọn khoảng thời gian hợp lệ.");
    }
    static List<Map<String,Object>> trend(List<Map<String,Object>> events,List<Map<String,Object>> bugs) {
        var days=new TreeMap<String,Map<String,Object>>();
        var latest=new LinkedHashMap<String,Map<String,Object>>();
        for(var event:events)latest.put(event.get("day")+"/"+event.get("rowId"),event);
        for(var event:latest.values()){
            var day=days.computeIfAbsent(String.valueOf(event.get("day")),TestAnalyticsService::emptyDay);
            String metric=switch(String.valueOf(event.get("status"))) {
                case "OK" -> "ok";
                case "NG" -> "ng";
                case "P" -> "pending";
                case "NA" -> "na";
                default -> null;
            };
            if(metric!=null)day.put(metric,(long)day.get(metric)+1);
        }
        for(var bug:bugs)days.computeIfAbsent(String.valueOf(bug.get("day")),TestAnalyticsService::emptyDay).put("bugs",((Number)bug.get("bugs")).longValue());
        return new ArrayList<>(days.values());
    }
    private static Map<String,Object> emptyDay(String date) {
        var day=new LinkedHashMap<String,Object>();day.put("day",date);day.put("ok",0L);day.put("ng",0L);day.put("pending",0L);day.put("na",0L);day.put("bugs",0L);return day;
    }
    static String returnKind(String before,String reason,String after,String actor,String verifier) {
        if("CLOSED".equals(before)&&"FIXED".equals(reason)&&Set.of("NEW","IN_PROGRESS","WAITING_CONFIRM").contains(after==null?"":after))return "reopened";
        if(!"NEW".equals(after))return null;
        if(actor!=null&&actor.equals(verifier)&&("WAITING_CONFIRM".equals(before)||"CLOSED".equals(before)&&"PROCESSED".equals(reason)))return "rejected";
        return null;
    }
    static List<Map<String,Object>> activity(List<Map<String,Object>> events) {
        var latest=new LinkedHashMap<String,Map<String,Object>>();
        for(var e:events)latest.put(e.get("actorId")+"/"+e.get("rowId"),e);
        var members=new LinkedHashMap<String,Map<String,Object>>();
        for(var e:latest.values()){
            if("UNEXECUTED".equals(e.get("status")))continue;
            var member=members.computeIfAbsent(String.valueOf(e.get("actorId")),id->{var m=new LinkedHashMap<String,Object>();m.put("actorId",id);m.put("actorName",e.get("actorName"));m.put("tested",0L);m.put("defective",0L);return m;});
            member.put("tested",(long)member.get("tested")+1);
            if(Boolean.TRUE.equals(e.get("hasBug"))||e.get("hasBug") instanceof Number n&&n.longValue()!=0)member.put("defective",(long)member.get("defective")+1);
        }
        return new ArrayList<>(members.values());
    }
}
