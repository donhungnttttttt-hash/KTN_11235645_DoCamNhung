# Softer Ticket status colors — 2026-11-21

## Request and design

The user supplied `E:/KLTN/bảng màu.jpg` and a project-overview screenshot, requesting less glaring status colors. This change targets the ten Ticket workflow statuses shown in that screenshot. The OK/NG/P/NA test-result palette previously selected by the user is unchanged.

Updated the existing shared `ticketColumns` configuration in `Frontend/src/app/features/work-items/ticketWorkflow.js`; overview bars, Kanban dots, detail badges and the action-composer status picker inherit it. After the initial pastel pass, the user specified orange/red/light-green/dark-green/yellow/gray/purple hues and supplied the olive-beige sample for converted QA. The final shades below follow that mapping while retaining muted saturation. Solid dark-green and dark-gray badges use the configured white `textColor`; other counts retain their existing dark foreground. No gradients or workflow/data changes were introduced.

| Status | Color |
| --- | --- |
| Xác nhận spec | `#F5BF88` (soft orange) |
| Chưa xử lý | `#D98282` (muted red) |
| Đang xử lý | `#B8DDB7` (light green) |
| Chờ xác nhận | `#F2DF8A` (yellow) |
| Đóng – Đã xử lý | `#43765B` (dark green, white text) |
| Đóng – Đã sửa | `#018ABE` (user's latest blue sample) |
| Đóng – Không thể tái hiện | `#D1D3D4` (light gray) |
| Đóng – Không xử lý | `#666A70` (dark gray, white text) |
| QA – Đóng – Không được hỗ trợ | `#B9A0CE` (purple) |
| QA – Đóng – Đã chuyển thành Bug | `#C6C39C` (provided olive-beige sample) |

Text labels continue to identify all statuses; color is supplemental. The existing neutral historical segment and its hidden-tile behavior are unchanged.

## Verification

- Existing work-items and three ProjectOverview test files: **182 tests / 23 files PASS**, rerun after the user's hue refinement.
- Vite build: **PASS**; existing large-chunk warning remains.
- Live Chrome project overview at **1440px and 390px**: all ten status backgrounds match the configuration, no horizontal page overflow, and completion remains `2/16 · 13%` for the inspected demo project.
- Measured foreground/background contrast for the actual dark/white number text ranges from **5.27:1 to 13.34:1** across all ten badges. This is a targeted contrast check, not a complete accessibility audit.
- Live Kanban: all ten column dots match the shared configuration. Detail badge and action-composer selected-status dot match the corresponding status color.
- Final desktop status-panel screenshot inspected; desktop/mobile computed-color checks rerun. Current evidence in ignored `var/workspace-ui-browser/ticket-status-refinement-20261121/` (`verification.json` and PNGs); the initial pastel pass remains in `ticket-soft-palette-20261121/`.
- No ticket updates or other business writes; dedicated browser closed. No new coverage measurement or exhaustive browser/role testing.

Skills: `brainstorming` (bounded palette choice within the user's request), `frontend-ui-engineering`, `browser-testing-with-devtools` (direct CDP fallback), `verification-before-completion`.

No remaining implementation work. Not committed or pushed.

## Final blue selection for “Đóng – Đã sửa”

The user subsequently selected `#018ABE` for `fixed`. Changed only that shared palette value. Existing dark foreground `#0F172A` has a calculated contrast of **4.57:1** on this blue; white would be lower, so the dark foreground remains.

Fresh checks after this single-value change: **20 tests / 2 files PASS** (`TicketComposerFiles`, `ProjectOverview.layout`); Vite build PASS; runtime module check confirms both `ticketColumns.fixed` and `ticketStateColor('CLOSED', 'FIXED')` return `#018ABE`. Browser checks and screenshots above predate this last blue selection and were not rerun. Other colors and workflow behavior are unchanged.
