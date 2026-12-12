# Table hint alignment — 2026-11-21

The user reported that “Kéo thanh cuộn ngang…” touched the project-list card edge and requested an audit for similar spacing problems.

## Findings and change

The project results card intentionally has zero padding so its table spans the card. Its heading and pagination each have 16px horizontal padding, but the shared `TableScroll` hint was rendered directly in that unpadded card. Before the change, the hint was 16px left of the heading. The first table column had a separate 24px inset, 8px deeper than the heading.

Added 16px inline margins to the hint only inside `.admin-projects-results` and aligned the first column's header and row cells to 16px. The shared hint remains aligned with existing content in cards that already supply padding.

Audited admin overview, projects, users, devices, audit log, project detail, ticket list, test-cycle list and management analysis at 1024px/390px; also inspected notes in the live test-case spreadsheet. The other inspected views already have appropriate content insets. No additional flush-edge issue was found in those views; this is a representative audit, not an exhaustive inspection of all roles and states.

## Verification

- `TableScroll.test.jsx`: **3/3 existing tests PASS** (horizontal hint visibility, resizing and interaction).
- Vite build: **PASS**, existing large-chunk warning remains.
- Chrome at **1440/1024/390/320px**: project heading, hint (when needed), column heading and first project text have identical left coordinates. Hint has 16px inset plus the card border on each side. No page-level horizontal overflow; table scrolling remains available at narrow widths.
- Before/after DOM measurements of the other 16 audited page/width combinations are unchanged. Screenshots inspected at 1024px and 320px.
- Evidence: ignored `var/workspace-ui-browser/table-hint-insets-20261121/` (`before.json`, `after.json`, `document-before.json`, `verification.json`, PNGs).
- No new tests or coverage measurement for this small CSS adjustment; no data/backend changes. Dedicated browser closed after verification.

Skills used: `frontend-ui-engineering`, `systematic-debugging`, `browser-testing-with-devtools` (direct CDP fallback), `verification-before-completion`.

No remaining implementation work. Not committed or pushed.
