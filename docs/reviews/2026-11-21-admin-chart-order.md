# Admin overview chart order — 2026-11-21

User requested the overall donut chart above “Dự án trong biểu đồ”. The dashboard now renders: **Biểu đồ toàn cảnh → Dự án trong biểu đồ → Biểu đồ từng dự án**. The project table and its metric explanation are composed as children between the overall and per-project sections of `AdminHealthCharts`. Existing values, links, selected colors and loading/error handling are preserved.

Verification:

- Existing `AdminHealthCharts` and `AdminDashboardPresentation` tests: **14/14 PASS**. Updated the presentation test's chart mock to render its children.
- Vite build: **PASS**, existing large-chunk warning remains.
- Dedicated Chrome at **1440px and 390px**: heading order and vertical positions confirmed; overall chart ends before the table starts, and the table ends before per-project charts. The table retains 11 active project rows and the charts retain all 12 projects.
- Desktop/mobile screenshots inspected; evidence saved under ignored `var/workspace-ui-browser/overview-order-20261121/`.
- No business writes, backend changes or new coverage measurement. Dedicated browser closed after verification. No remaining implementation work; not committed or pushed.

Skills: `frontend-ui-engineering`, `browser-testing-with-devtools` (direct CDP fallback), `verification-before-completion`.
