package vn.syp.tms.testcase;

import org.springframework.jdbc.core.JdbcTemplate;
import vn.syp.tms.shared.web.BusinessException;

/** Call within the result write transaction, after locking the project. */
public final class CaseResultRules {
    private CaseResultRules() {}
    public static void requireNoOpenQa(JdbcTemplate db,long project,long row) {
        if(db.queryForObject("""
            SELECT COUNT(*) FROM test_case_ticket_links l
            JOIN work_items w ON w.project_id=l.project_id AND w.id=l.work_item_id
            JOIN work_item_feature_context x ON x.project_id=w.project_id AND x.work_item_id=w.id
            JOIN ticket_workflow_metrics tw ON tw.project_id=w.project_id AND tw.work_item_id=w.id
            WHERE l.project_id=? AND l.row_id=? AND w.item_type='QA' AND x.deleted_at IS NULL AND NOT tw.finalized
            """,Long.class,project,row)>0)
            throw new BusinessException(409,"OPEN_QA_ON_CASE","Chưa thể chuyển sang OK: testcase còn QA chưa kết thúc. Hãy hoàn tất QA trước.");
    }
}
