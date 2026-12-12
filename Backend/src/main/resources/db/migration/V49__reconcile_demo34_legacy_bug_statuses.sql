-- User-requested reconciliation of the unmapped Bugs in the V34 demo projects.
-- The old terminal status does not establish a verified fix: return it to confirmation.
-- Preserve the original history, evidence, assignees and every already-mapped Ticket.
-- QA remains separate because its allowed workflow requires an explicit business decision.
UPDATE work_items w
JOIN work_item_feature_context x ON x.project_id = w.project_id AND x.work_item_id = w.id
JOIN projects p ON p.id = w.project_id
SET x.ticket_state = CASE
        WHEN w.status_code IN ('closed', 'resolved', 'recheck') THEN 'WAITING_CONFIRM'
        ELSE 'NEW'
    END,
    x.closure_reason = NULL,
    w.status_code = CASE
        WHEN w.status_code IN ('closed', 'resolved', 'recheck') THEN 'recheck'
        ELSE 'open'
    END,
    w.lock_version = w.lock_version + 1,
    w.updated_at = UTC_TIMESTAMP(6)
WHERE p.code IN ('TMS-DEMO34-MOBILE', 'TMS-DEMO34-WEB')
  AND w.item_type = 'BUG'
  AND x.ticket_state IS NULL
  AND x.deleted_at IS NULL;
