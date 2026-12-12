# Testing analytics

`GET /api/v1/projects/{projectId}/management-reports/analytics`

Required ISO-date query parameters: `from`, `to` (inclusive; valid MySQL dates, start year >=1000 and end year <=9998). Optional `featureId`, omitted for the full project. Calendar dates use Asia/Ho_Chi_Minh. The All preset uses from=1000-01-01 (database date lower bound), through today; the UI leaves the start date empty in this mode. Rolling1/3/6 month presets clamp to the last valid day of the target month. Custom ranges may exceed one year. Errors:422 invalid range,404 feature outside project/not found,403 guest. Project authorization runs before data access; USER needs membership, PM/ADMIN need reporting access.

Response fields:

- `activity`: `{actorId, actorName, tested, defective}`. Distinct rows per actual audit actor, latest event per actor/row within the period; a latest UNEXECUTED event excludes that row. Uses execution date when available, otherwise Vietnam audit date. `defective` is the subset with a currently linked nondeleted Bug created before the period ends, not ticket count or attribution of who caused a defect.
- `trend`: `{day, ok, ng, pending, na, bugs}` ordered by Vietnam calendar date. `ok`, `ng`, `pending`, and `na` count distinct cases whose last recorded result for that execution day is OK, NG, P (Pending), or NA respectively (deduplicated across actors). These are daily results, not cumulative status totals; repeated updates to the same case that day count only the last result. Execution date wins, otherwise Vietnam audit date. `bugs` counts nondeleted BUG tickets created that day in the selected active feature/document scope, including standalone Bugs. It is not NG case count or cumulative open Bug stock. Days with no events have zero values; the frontend preserves actual date spacing and zero gaps. The latest requested chart displays only **Case OK (green)** and **Case NG (red)** with shared date/feature filters, scale and hover details. Other response fields remain available for compatibility but do not affect that chart's scale or tooltip. This replaces the allocation dashboard/field at user request.
- `returns`: historical TICKET_ACTION events with id, ticketId, ticketNo, title, occurredAt, actorId/name, beforeState/reason, verifierId, afterState, kind. `reopened`: CLOSED/FIXED to NEW/IN_PROGRESS/WAITING_CONFIRM. `rejected`: verifier at that event returns WAITING_CONFIRM or CLOSED/PROCESSED to NEW. Comments are excluded. UI counts distinct tickets per category and across both; separately displays event count, filters kind and paginates10/page.
- `from`, `to`, `timeZone`.

Only current active features, committed nonarchived documents and nonarchived cases enter case metrics. Historical links deleted since execution cannot be reconstructed. This endpoint is read-only and introduces no schema migration. Existing `/summary` supplies feature progress and Bug state aggregates; existing report editing/publication contracts remain unchanged.

Verification and limitations: [implementation review](../reviews/2026-12-12-testing-analytics-dashboards.md).
