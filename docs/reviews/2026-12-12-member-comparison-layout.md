# Member comparison layout — 2026-12-12

Changed member activity to aligned rows: fixed name column, shared bar track and right-aligned case count/red defect ratio. Bars retain a common maximum scale; equal totals intentionally have equal lengths. No data changes. On narrow screens, the chart scrolls internally to preserve name/bar alignment.

Skill: frontend-ui-engineering. Verification: 49 component/page tests passed; production build passed (existing large-chunk warning). Live Chrome at 1440/768/390px confirmed vertically centered names/bars, common start/width, actual 2/24 fill ratio and no page overflow. Screenshot: `var/analysis-user-20261212/member-comparison-dashboard.png`. Coverage not measured. No commit/push.
