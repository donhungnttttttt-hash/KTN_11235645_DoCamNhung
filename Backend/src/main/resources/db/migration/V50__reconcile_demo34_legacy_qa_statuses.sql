-- Reconcile the remaining QA using the existing QA workflow, as requested.
-- Legacy progress/resolved/recheck/closed cannot establish a QA closure reason
-- or prove conversion to a separate Bug. Return these QA to spec confirmation.
-- Preserve original history, evidence, assignment and every already-mapped Ticket.
UPDATE work_items w
JOIN work_item_feature_context x ON x.project_id = w.project_id AND x.work_item_id = w.id
JOIN projects p ON p.id = w.project_id
SET x.ticket_state = 'SPEC_CONFIRM',
    x.closure_reason = NULL,
    w.status_code = 'clarify',
    w.lock_version = w.lock_version + 1,
    w.updated_at = UTC_TIMESTAMP(6)
WHERE p.code IN ('TMS-DEMO34-MOBILE', 'TMS-DEMO34-WEB')
  AND w.item_type = 'QA'
  AND x.ticket_state IS NULL
  AND x.deleted_at IS NULL;
