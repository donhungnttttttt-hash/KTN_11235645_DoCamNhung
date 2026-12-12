# Shared test-cycle scope — 2026-12-12

User requirement: every analysis dashboard follows the selected test cycle; selecting the whole project restores all data.

Verified existing wiring: summary issues and analytics requests receive the same selected feature ID. Backend scopes activity, daily Bug/OK trend, and reopened/rejected ticket history by project and feature. Progress filters the full feature catalog locally; dropdown retains every available choice. No additional production change was necessary.

Added a page-level regression test switching whole project → cycle A → cycle B → whole project. It checks progress, Bug columns, member activity, trend rendering, ticket history, API scope, and removal of previous member/ticket results.

Verification: 52 tests across ManagementAnalysisPage, TestDashboards and TestingTrend passed. Live Chrome and read-only API checks on project 9:

| Scope | Bugs | Tested cases | OK |
| --- | ---: | ---: | ---: |
| All | 105 | 572 | 364 |
| 13 | 30 | 168 | 108 |
| 14 | 45 | 245 | 155 |
| 15 | 30 | 159 | 101 |

Range: 2026-11-01 through 2026-12-12. Scoped totals sum to project totals; switching back restores the same values. Live return history is empty, so distinct history scope transitions are covered by the component fixture and backend query inspection. No native database fixture writes. Coverage not measured. Existing skills: tdd-workflow and verification-before-completion. No commit/push/deploy.
