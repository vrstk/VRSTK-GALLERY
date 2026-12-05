# VRSTK GALLERY — UX BROWSER QA v0.5.3
2026-12-05 | PHASE 04.2b | Verified browser baseline
Run [#9](https://github.com/vrstk/VRSTK-GALLERY/actions/runs/47384386126), commit fa80b75597c30f7e9531b4c39de00454902a00eb; HTML blob e36ac617df2f37610a81b0a0168ef5fdd90891ad.
| Engine | Version | PASS | FAIL | Job | Artifact |
|---|---|---:|---:|---|---|
| Chromium | 134.0.6998.35 | 575 | 0 | 145220732186 | 15865751649 |
| Firefox | 135.0 | 575 | 0 | 145220732787 | 15868665229 |
| WebKit | 18.4 | 575 | 0 | 145220732641 | 15867290858 |
Downloaded all three ZIPs. Parsed report.json in each archive, verified exact candidate version/blob, 575 unique test identities per engine (480 route, 5 keyboard, 90 axe); zero failures and zero reported axe violations; each ZIP has 90 PNGs and one JSON. Aggregate 1440 route + 15 keyboard + 270 accessibility = 1725 PASS. Route/axe setup includes nav label geometry assertions. Five viewports, A/B. No claims of complete WCAG compliance or current-version browser coverage.
## Sampled visual review
Inspected ten WebKit UX05 images (A/B × 320x640, 360x800, 412x915, 768x1024, 800x360) as a contact sheet of cropped phone areas. Brand readable, previous mid-word breaks not observed. A wraps whole buttons into two rows at 320/360; B keeps four destinations on a single row in reviewed samples, with separate Add button above. Recommend B as UX baseline subject to owner approval and native ergonomic review; A remains valid comparison. Full-page screenshots show scrollable wireframe, not fixed Android bottom bar. Not all 270 screenshots visually inspected.
## Boundaries
Automatic browser baseline PASS; manual native touch, actual browser 200% zoom, TalkBack, every screen/state visual audit, real provider/OS integrations and complete S/N E2E not validated. UX prototype is simulated only. G01–G13 pending. No new prototype or workflow changes in this report; no Android code, main or deployment.
