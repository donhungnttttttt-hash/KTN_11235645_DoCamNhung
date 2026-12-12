package vn.syp.tms.admin;

import java.time.*;

import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;
import vn.syp.tms.identity.IdentityService;
import vn.syp.tms.reporting.ReportMetrics;
import vn.syp.tms.workitem.WorkItemStore;
import vn.syp.tms.shared.search.MultiWordSearch;
import static vn.syp.tms.workitem.WorkItemStore.*;

@Service
@Transactional(readOnly=true,isolation=Isolation.REPEATABLE_READ,timeout=30)
public class AdminOverviewService {
    private final WorkItemStore db;
    private final IdentityService identity;
    public AdminOverviewService(WorkItemStore db,IdentityService identity) {this.db=db;this.identity=identity;}
    private void authorize(String actor) {
        // Read the enabled account each time, even when session authorities are stale.
        if(!"ADMIN".equals(identity.current(actor).getRole())) fail(403,"FORBIDDEN","Chỉ ADMIN được truy cập quản trị hệ thống.");
    }
    private void scope(Long projectId) {
        if(projectId!=null) db.row("SELECT id FROM projects WHERE id=?",projectId);
    }
    private String filter(Long id) {return id==null?"":" AND p.id=?";}
    private Object[] args(Long id) {return id==null?new Object[0]:new Object[]{id};}
    private static final String PROJECTS="""
        SELECT p.id,p.code,p.name,p.description,p.timezone,p.created_at AS createdAt,p.archived_at AS archivedAt,p.lock_version AS version,
        COALESCE(m.members,0) AS activeMembers,COALESCE(m.pmCount,0) AS activePmCount,m.pmNames,
        COALESCE(r.total,0) AS total,COALESCE(r.na,0) AS na,COALESCE(r.ok,0) AS ok,COALESCE(r.ng,0) AS ng,COALESCE(r.pending,0) AS pending,COALESCE(r.fixed,0) AS fixed,
        (SELECT COUNT(*) FROM device_allocations l WHERE l.project_id=p.id AND l.returned_at IS NULL) AS heldDevices,
        COALESCE(b.openBugs,0) AS openBugs,COALESCE(b.awaitingVerification,0) AS awaitingVerification,
        COALESCE(b.fixedBugs,0) AS fixedBugs,COALESCE(b.cannotReproduceBugs,0) AS cannotReproduceBugs,
        COALESCE(b.wontFixBugs,0) AS wontFixBugs,COALESCE(b.legacyBugs,0) AS legacyBugs
        FROM projects p
        LEFT JOIN (SELECT m.project_id,COUNT(*) AS members,SUM(m.project_role='PM') AS pmCount,
            GROUP_CONCAT(CASE WHEN m.project_role='PM' THEN u.display_name END ORDER BY u.display_name SEPARATOR ', ') AS pmNames
            FROM project_memberships m JOIN identity_users u ON u.id=m.user_id WHERE m.active=TRUE AND u.enabled=TRUE GROUP BY m.project_id) m ON m.project_id=p.id
        LEFT JOIN (SELECT r.project_id,COUNT(*) AS total,SUM(r.result_status='NA') AS na,
            SUM(r.result_status='OK') AS ok,SUM(r.result_status='NG') AS ng,SUM(r.result_status='P') AS pending,SUM(r.result_status='FIXED') AS fixed
            FROM import_rows r JOIN import_batches d ON d.project_id=r.project_id AND d.id=r.batch_id
            JOIN testing_features f ON f.project_id=d.project_id AND f.id=d.feature_id
            WHERE r.target_case_id IS NOT NULL AND d.status='COMMITTED' AND d.archived_at IS NULL AND f.archived_at IS NULL
            GROUP BY r.project_id) r ON r.project_id=p.id
        LEFT JOIN (SELECT w.project_id,SUM(NOT tw.finalized) AS openBugs,SUM(tw.awaiting_verification) AS awaitingVerification,
            SUM(COALESCE(tw.fixed,FALSE)) AS fixedBugs,SUM(x.closure_reason='CANNOT_REPRODUCE') AS cannotReproduceBugs,
            SUM(x.closure_reason='WONT_FIX') AS wontFixBugs,SUM(tw.legacy_workflow) AS legacyBugs
            FROM work_items w JOIN ticket_workflow_metrics tw ON tw.project_id=w.project_id AND tw.work_item_id=w.id
            JOIN work_item_feature_context x ON x.project_id=w.project_id AND x.work_item_id=w.id
            JOIN testing_features f ON f.project_id=x.project_id AND f.id=x.feature_id
            LEFT JOIN import_batches d ON d.project_id=x.project_id AND d.id=x.document_id
            WHERE w.item_type='BUG' AND x.deleted_at IS NULL AND f.archived_at IS NULL AND d.archived_at IS NULL
            GROUP BY w.project_id) b ON b.project_id=p.id
        WHERE 1=1
        """;
    private Map<String,Object> enrich(Map<String,Object> row) {
        row.put("metrics",ReportMetrics.counts(number(row,"total"),number(row,"na"),number(row,"ok"),number(row,"ng"),number(row,"pending"),number(row,"fixed")));

        for(String key:List.of("total","na","ok","ng","pending","fixed")) row.remove(key);
        return row;
    }
    public AdminDtos.Page<Map<String,Object>> projects(String actor,Long projectId,String keyword,int page,int size) {
        return projects(actor,projectId,keyword,page,size,"id",null,null);
    }
    public AdminDtos.Page<Map<String,Object>> projects(String actor,Long projectId,String keyword,int page,int size,String sort,LocalDate createdFrom,LocalDate createdTo) {
        authorize(actor);
        if(page<0 || size<1 || size>100 || keyword!=null && keyword.length()>100) fail(422,"VALIDATION_ERROR","Bộ lọc hoặc phân trang không hợp lệ.");
        scope(projectId);
        var search=MultiWordSearch.sql(keyword,"p.code","p.name");
        var params=new ArrayList<Object>(Arrays.asList(args(projectId)));params.addAll(search.args());
        if(sort==null || !Set.of("id","newest","oldest").contains(sort) || createdFrom!=null && createdTo!=null && createdFrom.isAfter(createdTo))
            fail(422,"VALIDATION_ERROR","Thứ tự hoặc khoảng ngày tạo không hợp lệ.");
        String where=filter(projectId)+search.sql();
        // The admin date controls use Vietnam calendar days; stored timestamps are UTC.
        var zone=ZoneId.of("Asia/Ho_Chi_Minh");
        if(createdFrom!=null){where+=" AND p.created_at>=?";params.add(java.sql.Timestamp.from(createdFrom.atStartOfDay(zone).toInstant()));}
        if(createdTo!=null){where+=" AND p.created_at<?";params.add(java.sql.Timestamp.from(createdTo.plusDays(1).atStartOfDay(zone).toInstant()));}
        String order="newest".equals(sort)?"p.created_at DESC,p.id DESC":"oldest".equals(sort)?"p.created_at ASC,p.id ASC":"p.id";
        long count=db.count("SELECT COUNT(*) FROM projects p WHERE 1=1"+where,params.toArray());
        params.add(size);params.add((long)page*size);
        var rows=db.rows(PROJECTS+where+" ORDER BY "+order+" LIMIT ? OFFSET ?",params.toArray());
        rows.forEach(this::enrich);
        addDeadlineCounts(rows,milestones(projectId,Instant.now()));
        return new AdminDtos.Page<>(rows,page,size,count);
    }
    public Map<String,Object> project(String actor,long projectId) {
        authorize(actor);scope(projectId);
        var result=enrich(db.row(PROJECTS+" AND p.id=?",projectId));
        var milestones=milestones(projectId,Instant.now());addDeadlineCounts(List.of(result),milestones);
        result.put("milestones",milestones);result.put("verificationBugs",awaitingBugs(projectId));return result;
    }
    @SuppressWarnings("unchecked")
    public AdminDtos.Overview overview(String actor,Long projectId) {
        authorize(actor);scope(projectId);Instant asOf=Instant.now();
        var projects=db.rows(PROJECTS+filter(projectId)+" ORDER BY p.id",args(projectId));projects.forEach(this::enrich);
        var metrics=ReportMetrics.aggregate(projects.stream().map(p->(Map<String,Object>)p.get("metrics")).toList());
        for(String outcome:List.of("fixedBugs","cannotReproduceBugs","wontFixBugs","legacyBugs"))metrics.put(outcome,projects.stream().mapToLong(p->number(p,outcome)).sum());
        String userScope=projectId==null?"":" WHERE EXISTS(SELECT 1 FROM project_memberships m WHERE m.user_id=u.id AND m.active=TRUE AND m.project_id=?)";
        var roles=db.rows("SELECT u.role_code AS role,COUNT(*) AS total,SUM(u.enabled) AS enabled FROM identity_users u"+userScope+" GROUP BY u.role_code ORDER BY u.role_code",args(projectId));
        long totalUsers=roles.stream().mapToLong(r->number(r,"total")).sum();long enabledUsers=roles.stream().mapToLong(r->number(r,"enabled")).sum();
        var milestones=milestones(projectId,asOf);
        addDeadlineCounts(projects,milestones);
        var attention=new LinkedHashMap<String,Object>();
        // Archived milestones remain in historical project details, but no longer request action.
        var actionableMilestones=milestones.stream().filter(m->!Boolean.TRUE.equals(m.get("projectArchived"))).toList();
        var overdue=actionableMilestones.stream().filter(m->"OVERDUE".equals(m.get("deadlineStatus"))).toList();
        attention.put("overdueMilestones",overdue.stream().limit(20).toList());attention.put("overdueMilestoneCount",overdue.size());
        var withoutPm=projects.stream().filter(p->p.get("archivedAt")==null && number(p,"activePmCount")==0).toList();
        attention.put("withoutPm",withoutPm.stream().limit(20).toList());attention.put("withoutPmCount",withoutPm.size());
        attention.put("insufficientMilestoneData",actionableMilestones.stream().filter(m->"INSUFFICIENT_DATA".equals(m.get("deadlineStatus"))).count());
        var awaiting=awaitingBugs(projectId);
        attention.put("awaitingVerification",awaiting);
        var inventory=inventory(projectId,asOf);
        attention.put("overdueReturns",inventory.get("overdueReturns"));
        attention.put("overdueReturnCount",inventory.get("overdueReturnCount"));
        return new AdminDtos.Overview(asOf,"feature-cases-v1",projectId,projects.size(),projects.stream().filter(p->p.get("archivedAt")==null).count(),totalUsers,enabledUsers,
            projects.stream().mapToLong(p->number(p,"openBugs")).sum(),projects.stream().mapToLong(p->number(p,"awaitingVerification")).sum(),metrics,roles,
            projects,attention,inventory);
    }
    private Map<String,Object> inventory(Long projectId,Instant asOf) {
        String where=projectId==null?"":" WHERE l.project_id=?";
        var groups=db.rows("SELECT a.type,CASE WHEN l.id IS NOT NULL THEN 'ALLOCATED' ELSE a.condition_code END AS status,COUNT(*) AS total FROM device_assets a LEFT JOIN device_allocations l ON l.active_asset_id=a.id"+where+" GROUP BY a.type,status ORDER BY a.type,status",args(projectId));
        var result=new LinkedHashMap<String,Object>();
        for(String status:List.of("AVAILABLE","ALLOCATED","MAINTENANCE","RETIRED"))result.put(status.toLowerCase(Locale.ROOT),groups.stream().filter(g->status.equals(g.get("status"))).mapToLong(g->number(g,"total")).sum());
        result.put("byTypeAndStatus",groups);
        var allocations=db.rows("SELECT l.id,l.project_id AS projectId,p.name AS projectName,p.timezone,a.asset_code AS assetCode,l.expected_return_on AS expectedReturnOn FROM device_allocations l JOIN device_assets a ON a.id=l.asset_id JOIN projects p ON p.id=l.project_id WHERE l.returned_at IS NULL AND l.expected_return_on IS NOT NULL"+filter(projectId)+" ORDER BY l.expected_return_on,l.id",args(projectId));
        var overdue=allocations.stream().filter(l->{Object raw=l.get("expectedReturnOn");LocalDate date=raw instanceof java.sql.Date d?d.toLocalDate():LocalDate.parse(raw.toString());return date.isBefore(asOf.atZone(ZoneId.of(l.get("timezone").toString())).toLocalDate());}).toList();
        result.put("overdueReturnCount",overdue.size());result.put("overdueReturns",overdue.stream().limit(20).toList());
        return result;
    }
    private List<Map<String,Object>> milestones(Long projectId,Instant asOf) {
        return new ProjectDeadlines(db).milestones(projectId,asOf);
    }
    private List<Map<String,Object>> awaitingBugs(Long projectId) {
        return db.rows("SELECT w.id,w.project_id AS projectId,p.name AS projectName,w.item_key AS itemKey,w.title FROM work_items w JOIN ticket_workflow_metrics tw ON tw.project_id=w.project_id AND tw.work_item_id=w.id JOIN projects p ON p.id=w.project_id JOIN work_item_feature_context x ON x.project_id=w.project_id AND x.work_item_id=w.id JOIN testing_features f ON f.project_id=x.project_id AND f.id=x.feature_id LEFT JOIN import_batches d ON d.project_id=x.project_id AND d.id=x.document_id WHERE w.item_type='BUG' AND tw.awaiting_verification=TRUE AND x.deleted_at IS NULL AND f.archived_at IS NULL AND d.archived_at IS NULL"+filter(projectId)+" ORDER BY w.id LIMIT 20",args(projectId));
    }
    private void addDeadlineCounts(List<Map<String,Object>> projects,List<Map<String,Object>> milestones) {
        var overdue=new HashMap<Long,Long>();var missing=new HashMap<Long,Long>();
        milestones.forEach(m->{if("OVERDUE".equals(m.get("deadlineStatus"))) overdue.merge(number(m,"projectId"),1L,(a,b)->Objects.requireNonNull(a)+Objects.requireNonNull(b));
            if("INSUFFICIENT_DATA".equals(m.get("deadlineStatus"))) missing.merge(number(m,"projectId"),1L,(a,b)->Objects.requireNonNull(a)+Objects.requireNonNull(b));});
        projects.forEach(p->{p.put("overdueMilestones",overdue.getOrDefault(number(p,"id"),0L));p.put("insufficientMilestoneData",missing.getOrDefault(number(p,"id"),0L));});
    }
}
