# Reconcile legacy Ticket data — 2026-11-21

## Request and current scope

The user requested that Tickets labelled Cần đối chiếu lịch sử be moved to Chưa xử lý or Chờ xác nhận. Live inspection found **16** unmapped Tickets: eight Bugs and eight QA, split equally between `TMS-DEMO34-MOBILE` and `TMS-DEMO34-WEB`. Earlier UI work removed only the overview tile; it did not migrate these records.

**Completed.** The user clarified that QA must use its existing QA states. The eight unmapped QA now use `SPEC_CONFIRM` (Xác nhận spec); the eight Bugs use NEW/WAITING_CONFIRM. QA workflow validation, permissions, default state and QA-to-Bug conversion rules remain unchanged. All 16 previously unmapped Tickets now have valid states; the main database has zero unmapped Ticket contexts.

## Applied change

Flyway **V49__reconcile_demo34_legacy_bug_statuses.sql** applies a single atomic update to unmapped, non-deleted Bugs in the two V34 demo projects:

- Old `clarify`, `ready`, `planning` → `NEW` / legacy mirror `open`: **6 Bugs**.
- Old `closed` → `WAITING_CONFIRM` / legacy mirror `recheck`: **2 Bugs**. The migration also treats any unmapped `resolved` / `recheck` as awaiting confirmation, not verified fixed.
- Clears the closure reason, increments optimistic-lock version and refreshes the update timestamp. Preserves original history, content, assignment and other fields. The pre-existing history and local backup retain the old states; Flyway records the data-reconciliation operation.
- Does not affect already-mapped Tickets, QA, other projects or seed new records. Migration can also run on a release database without demo projects.

## Verification and live application

1. Full local database snapshot before changes: ignored `var/legacy-ticket-20261121/backup-before.sql`, **9,141,067 bytes**, SHA-256 in its manifest. Session tables excluded. Additional complete Ticket/context snapshots saved before and after application.
2. Red verification: `NativeLegacyBugReconciliationTest` failed because V49 did not exist. After implementation, **9 tests PASS, none skipped**: isolated native reconciliation (1), Flyway version namespace (1), TicketWorkflow (7).
3. Native test on the prepared disposable schema upgraded **V48 → V49**. Verified eight targeted Bugs, 6/2 mapping, version increments, preservation of all other Ticket fields/rows, unchanged checksums for 11 other tables, Flyway validation and a second migrate applying zero migrations. This upgrade test requires a pre-V49 disposable fixture; the prepared fresh schema is now at V49.
4. Packaged JAR successfully with `-DskipTests` after the test run. A separate migration job then applied V49 to the user's local `tms` database, without restarting backend or changing Flyway history manually. V49 checksum **1535060417**, success=1.
5. V49 main-database verification: **8 Bugs changed, 254 other Tickets identical**, 11 other table checksums and all Flyway history through V48 unchanged. The eight QA were handled separately in V50 below.
6. Isolated release schema, with demo locations disabled: migrated to V49 successfully; six business table checksums unchanged.
7. Pinned the existing V48 upgrade test to target 48 so later data migrations cannot invalidate its data-preservation scope. Its checks plus namespace validation passed again (**2 tests**); this follow-up ran on the already-upgraded disposable database and is not a new V47→V48 upgrade claim.
8. V49 live Chrome verification showed Bugs 4/5/6 as Chưa xử lý and Bug 10 as Chờ xác nhận. At that checkpoint four QA per project still had the legacy label; V50 resolves those actual records.

Evidence and restricted logs are in ignored `var/legacy-ticket-20261121/`; no credentials were printed. `git diff --check` passes. No full backend suite or new coverage percentage was measured. Existing Flyway/MySQL-version warning remains; migrations and validation passed on this machine.

## QA completion — V50

- Added `V50__reconcile_demo34_legacy_qa_statuses.sql`. Only unmapped, non-deleted QA in the two DEMO34 projects are affected: #12, #14, #15 and #16 per project. Each becomes `SPEC_CONFIRM`, mirrored as `clarify`, with no closure reason; lock version increments and update timestamp refreshes. The old statuses do not establish unsupported closure or prove conversion to a separate Bug, so no closed outcome is inferred.
- Existing Java workflow/command code and its workflow tests are unchanged. No frontend label substitution or new QA state was introduced.
- New isolated migration regression test reproduced the missing V50 failure, then passed. **9 tests PASS, 0 skipped**: native QA reconciliation (1), migration namespace (1), unchanged TicketWorkflow tests (7). V49→V50 verified all eight QA, valid canonical QA combinations, unchanged other Ticket fields/rows and 11 table checksums, zero remaining unmapped records in the two projects, successful Flyway validation and a second migrate applying zero changes.
- A new full local backup was taken before V50: ignored `backup-before-qa.sql`, **8,432,137 bytes**, SHA-256 in `backup-qa-manifest.json`; session tables excluded. Main Ticket/context snapshots and prior Flyway history were captured immediately before application.
- Packaged JAR successfully after tests, then applied the migration-only job to local `tms`: **V50 checksum 1164840002, success=1**. No backend restart was required because the existing workflow already accepts SPEC_CONFIRM.
- Main verification: **8 QA changed, 254 other Tickets identical**, 11 table checksums and Flyway history through V49 unchanged. Zero unmapped Ticket contexts remain across the database. A release schema without demo data also upgraded V49→V50 with six business table checksums unchanged.
- Live Chrome verification passed in both Mobile and Web: all eight QA show Xác nhận spec, all eight V49 Bug states remain correct, no legacy banner is rendered, and QA detail pages open successfully. Screenshots and verification JSON are in ignored `var/legacy-ticket-20261121/`.

## Remaining work and limits

No remaining work for this data correction. Full backend suite and coverage percentage were not measured; focused migration/workflow tests, release no-op, data preservation and live UI reads were verified. Upgrade tests require disposable fixtures at their stated prior versions; the prepared fresh and release schemas are now V50. No commit or push was performed.

Skills: `deprecation-and-migration`, `tdd-workflow`, `git-workflow-and-versioning`, `verification-before-completion`; browser verification via isolated Chrome/CDP. Not committed or pushed.
