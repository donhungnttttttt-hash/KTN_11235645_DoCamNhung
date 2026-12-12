# Chart counts and hover — 2026-12-12

Member chart: removed external red ratio; each stacked segment shows its case count. ResizeObserver measures the available width and hides labels that do not fit. Native title tooltips retain exact segment counts; full bar accessible label includes total and defective counts. Pale red remains first, totals remain on the right.

Trend chart: 1.5px lines and smaller points. Pointer movement across the plot snaps to the nearest calendar day with a 1px grey vertical guide, highlighted values and a nearby tooltip showing date/new Bugs/OK cases. Empty intermediate days show zero. SVG screen transform accounts for resizing and scrolling. Mouse leave clears selection; keyboard focus still selects data points.

Verification: regression test failed before member markup changes, then52 reporting tests PASS; build PASS with pre-existing chunk-size warning. Live Chrome checks visible inline values at1440px, hidden narrow labels at390px with tooltips retained, pointer crosshair/tooltip and clearing on leave. Browser assertion uses attached line rather than visible bounding box because vertical SVG line has zero geometry width. Screenshots: `var/analysis-user-20261212/counts-inside-bars.png`, `trend-crosshair.png`. Coverage not measured. No data changes, commit or push.
