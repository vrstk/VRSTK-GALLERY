# VRSTK GALLERY — UX BROWSER QA #6 / v0.5.3 visual correction
PHASE 04.2b | 2026-12-04
## Verified candidate v0.5.2
Run 47353020924, commit dcb2d8578d40c5809a9faf64c0864588296f76db, HTML blob 5cec81fcd3cbe465fb1fb94c217f9f047d319cad.
| Engine | Version | PASS | FAIL | Job | Artifact |
|---|---|---:|---:|---|---|
| Chromium | 134.0.6998.35 | 575 | 0 | 145110159084 | 15850852815 |
| Firefox | 135.0 | 575 | 0 | 145110159131 | 15851700738 |
| WebKit | 18.4 | 575 | 0 | 145110158427 | 15852735507 |
All three JSON reports downloaded and verified: identical source blob and version, 480 route/viewport/variant checks, 5 keyboard/focus cases, 90 axe cases per engine, no failures or axe violations in tested states. Total 1725/1725, 270 screenshot files, each archive 91 entries including report.json. 144 previous WebKit failures resolved. This validates the compact-select correction as a group, not a proof of exact internal WebKit root cause. Pinned Playwright 1.51.0; not coverage of every deployed browser version.
## Sampled visual review
Opened a WebKit contact sheet of nine route screenshots at 412x915 A and a ten-image comparison UX05, both variants and all five viewports. No horizontal root overflow visible in reviewed samples. Found visual defects despite green automated checks: at 320px brand breaks inside words (VRST/K, GALL/ERY); 320/360/412px navigation may break single-word labels (e.g. Альбомы), most evident variant A. Variant B gives more room but not a proven usability winner. UX02 screenshot is the empty first-launch/skip path, not populated gallery. Not all 270 screenshots individually reviewed; no manual touch/zoom/assistive technology validation.
## Corrective candidate v0.5.3
- e9c6a9bd273f79c19f5d53ee64c82b580e2a9b8f: narrow brand own row; whole-word brand wrap; nav controls can wrap as entire buttons, nowrap labels, minimum 48px height and 44px width. No route changes. A/B choice not finalized.
- f1061afdcdede1bf2dd39e2516599c4471526718: pin version and blob e36ac617df2f37610a81b0a0168ef5fdd90891ad.
- fa80b75597c30f7e9531b4c39de00454902a00eb: retain entire 1725-check matrix; additional label geometry assertions in route and axe setup (scroll/client width, word-break/wrap, nowrap and target height). No relaxation of overflow test.
- Run #9 (47384386126) launched, in_progress when inspected. Evaluate exact snapshot and new screenshots before accepting. Intermediate push runs may be superseded.
## Acceptance boundary
64 scenario conditions have historical partial logical evidence, not full E2E; manual review, 200% zoom, TalkBack and Android technical gates remain open. No user approval inferred. Next: QA #9, sampled screenshots on narrow screens, candidate UX DESIGN v1.0 and explicit A/B decision/owner acceptance. G01–G13 pending; Main unchanged 8984e1dc2ec4929cdc581446d1eee17bc769661e; no Android code or deployment.
