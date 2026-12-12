# Compact test-cycle filters — 2026-11-21

User request: remove the two explanatory lines below the date filters, align Áp dụng / Xóa bộ lọc with Đã lưu trữ, and reduce the filter panel height.

## Changes

- `FeatureListFilters.jsx`: removed the timezone and apply-help paragraphs; checkbox and action buttons are direct siblings in the footer. Removed references to the deleted hint ID. Date validation still links the start-date input to the live error message.
- `testing.css`: filter panel padding reduced to 12px vertically, field/label gaps reduced, footer centered with an 8px top gap, and compact desktop controls. Mobile retains wrapping and 44px action-button targets.
- Date fields, sorting, archive selection, apply/clear behavior and result queries remain intact.

## Verification

- **9 existing `TestingFeaturesPage` tests PASS**, including combined filters, clearing, reversed date ranges, date display and pagination.
- **Vite production build PASS**; existing large-bundle warning remains.
- Chrome measurements at 1440px and 1024px: panel height **216.5 → 133.5px** (approximately 38% reduction); checkbox label and both buttons have identical vertical centers.
- Chrome measurements at 390px: **555.5 → 417px**; at 320px: **575 → 417px**. Narrow layouts wrap the buttons below the checkbox without horizontal page overflow or buttons exceeding the panel.
- Before/after screenshots inspected. Both help paragraphs are absent and no dangling `aria-describedby` IDs remain at all four widths.
- Live browser interaction: reversed dates retain focus on the start-date input and a valid ARIA error association; Xóa bộ lọc clears values/error and restores the default sort.
- `git diff --check` PASS. No new coverage measurement; no new unit tests for this presentation change.

Browser evidence: ignored `var/workspace-ui-browser/compact-feature-filter-20261121/` contains before/after geometry, screenshots and interaction checks. Dedicated Chrome profile; no business-data writes.

Skills: `frontend-ui-engineering`, `browser-testing-with-devtools` (direct CDP), `git-workflow-and-versioning`, `verification-before-completion`.

No remaining implementation work. No backend/database changes; not committed or pushed.
