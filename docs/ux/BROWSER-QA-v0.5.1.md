# VRSTK GALLERY — UX BROWSER QA #1 / v0.5.1 candidate
PHASE 04.2b | 2026-12-04
Run 47292175491, commit 167714cc65ff3ed377981fa58d52f271d63d088f, HTML blob 7d031ea1bf292b3a98f7941cf7ae2de13b9d163a.
## Confirmed results
| Browser | PASS | FAIL | Job |
|---|---:|---:|---|
| Chromium | 575 | 0 | 144902955827 |
| Firefox | 575 | 0 | 144902955797 |
| WebKit | 431 | 144 | 144902955447 |
All jobs completed, evidence upload succeeded. 1581/1725 checks passed. WebKit failure logs: 144 entries, all horizontal overflow; 118 route checks and 26 accessibility checks stopped before axe execution. No keyboard failures reported. Other 64 WebKit axe checks passed. No claim of full WCAG compliance.
| Viewport | Route failures | Accessibility blocked |
|---|---:|---:|
| 320x640 | 34 | 8 |
| 360x800 | 20 | 4 |
| 412x915 | 6 | 0 |
| 768x1024 | 34 | 8 |
| 800x360 | 24 | 6 |
Artifacts confirmed, not visually inspected: Chromium 15819998955, Firefox 15819229902, WebKit 15820104314. Logs also report Node 20 action deprecation; jobs executed on Node 24, no setup failure.
## Candidate corrections
- 36d2108a403403cf6d379fd37c2755c2dbc1cf32: prototype v0.5.1 CSS explicit minmax(0,1fr) grid tracks, constrained flex/grid children, controls and select widths, text wrapping and narrow nav. Suspected intrinsic width cause, not yet proved; no root overflow masking.
- fcd593f5add90eb0ca14545f1e8dc8b8212f580d: version and exact blob eca690e85f2c7a1cbfe63aa112e69d3c49c28cf3 synchronized in qa-paths.json.
- eeee0f12027f5525dfbe483b06114760829635bc: runner logs root width and offending element geometry, saves screenshots on route failure. Original 1725-test matrix and overflow assertion retained. Sequential commits can trigger superseded runs; final candidate run is identified by eeee0f1, previous runs do not establish candidate PASS.
## Open
Verify all three final-candidate jobs and resolve any remaining overflow/axe violations. Manual visual review, 200% zoom, TalkBack, device QA not done. G01–G13 pending. No UI approval. No Android app code, publication, main changes. Main SHA 8984e1dc2ec4929cdc581446d1eee17bc769661e confirmed unchanged.
