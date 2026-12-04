# VRSTK GALLERY — UX BROWSER QA #4 / v0.5.2 candidate
PHASE 04.2b | 2026-12-04
## Confirmed run #4
Run 47296727127; commit eeee0f12027f5525dfbe483b06114760829635bc; candidate v0.5.1 blob eca690e85f2c7a1cbfe63aa112e69d3c49c28cf3.
| Engine | PASS | FAIL | Job |
|---|---:|---:|---|
| Chromium | 575 | 0 | 144918029690 |
| Firefox | 575 | 0 | 144918029767 |
| WebKit | 431 | 144 | 144918029199 |
All jobs completed; artifact upload succeeded. 1581/1725 checks passed. WebKit failure distribution unchanged versus #1: 118 route and 26 accessibility checks blocked by horizontal overflow. No new observed Chromium/Firefox failures. No claim that WebKit was fixed by v0.5.1.
## Diagnostic evidence
Geometry captured by QA #4: at 320px variant A, 17 routes overflow. All 17 have full route titles of 23–36 characters, all reported offending element lists empty. UX07 root scrollWidth 368px, UX23 390px, UX34 457px, UX48 461px, viewport 320px. Width pattern suggests selected native catalog option text/anonymous control content rather than outer element bounding boxes; this is a hypothesis, not a confirmed root cause. Same failures both A/B. Do not mask overflow at the document root.
## Candidate v0.5.2
- 3fdf9db10366b67fb8146e54183e6fdb4a510d82: shorten 48 native route option labels, retain full route title in visible aria-live description; shorten 64 scenario option labels to stable IDs while retaining full route and outcome in scenarioInfo; explicitly constrain native select appearance/width, retain native keyboard selection and labels. No changes to application flow or route IDs.
- dcb2d8578d40c5809a9faf64c0864588296f76db: pin source blob 5cec81fcd3cbe465fb1fb94c217f9f047d319cad and version 0.5.2 in qa-paths.json. Readback confirms exact match and 48 paths.
- Run #6 (47353020924) in_progress, full 1725-test matrix unchanged. Intermediate commit may trigger superseded run; evaluate exact candidate #6, not older runs.
## Open
Browser validation of hypothesis; no visual inspection of screenshots yet. If overflow persists, inspect text ranges/native control scroll geometry and focus-induced scroll independently; do not reduce acceptance threshold. Manual 200% zoom, TalkBack and UX owner acceptance pending. G01–G13 PENDING. Main unchanged 8984e1dc2ec4929cdc581446d1eee17bc769661e; no Android development, APK or deployment.
