# Bug status pie — 2026-12-12

Replaced status columns with a proportional SVG pie. Retains status palette and shared cycle filter. Visible slice counts, legend with counts/percentages, total and native slice tooltips. Small slices keep values in legend/tooltips; single status uses full circle; zero total uses empty state. Responsive wrapping and no new dependency.

Verification:51 tests PASS; build PASS with existing large-chunk warning. Live Chrome four slices and whole-project/feature15/whole-project totals105/30/105;1440/768/390px without page overflow. Screenshots under `var/analysis-user-20261212/bug-pie-*.png`. Skill: frontend-ui-engineering. Coverage not measured. No database change, commit or push.
