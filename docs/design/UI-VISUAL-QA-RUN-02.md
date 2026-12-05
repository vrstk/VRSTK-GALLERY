# VRSTK GALLERY — UI VISUAL QA #2 / corrective candidate v0.4.1
2026-12-05 | PHASE 05.3b | Verified v0.4.0 automatic result; visual corrections require repeat QA.
## Evidence
Run [47495581070](https://github.com/vrstk/VRSTK-GALLERY/actions/runs/47495581070), commit cd03bd7c5230e95d1344693c3b425b01f68dcea2, manifest d2f31e7868ed499bb4012ad370b9fbd58235c59c, runner 93d194d674f0b1618d833f170da79a5fffa695b3.
| Browser | Version | Board cases | Font probes | Screenshot files | Artifact |
|---|---|---:|---:|---:|---|
| Chromium | 134.0.6998.35 | 30/30 | 5/5 | 452 | 15921978240 |
| Firefox | 135.0 | 30/30 | 5/5 | 452 | 15923025762 |
| WebKit | 18.4 | 30/30 | 5/5 | 452 | 15922931448 |
All archives downloaded, ZIP CRC checked, report.json parsed. Each: 461 entries (452 PNGs, report and 8 font provenance files), 30 passing cases covering 1356 figure occurrences across 3 host widths. 90/90 board cases, 4068 figure occurrences, 1356 screenshots, font_status PASS each. Chromium CDP confirms Fira Sans on sampled elements across all 10 boards (Bold, Medium, ExtraBold), FiraCode_400wght in settings; cross-engine canvas Latin/Cyrillic font probes match for 400/500/700/800 and Fira Code 400. Font binaries not in artifacts. These results validate tested geometry and font probes, not all glyphs or native font packaging.
## Sampled visual review
Viewed WebKit contact sheets: all 8 dark core routes at 320px (UX01/02/05/13/15/19/30/32), 6 light storage routes (UX16/21/23/24/25/26), 5 light access routes (UX27/31/36/37/38), total 19 screenshots. Observed UX01 actions "Выбрать папку" and "Пропустить" below initial visible area; UX23 COPY consequence below scroll fold while confirmation visible. Intentional content scrolling elsewhere is not itself a defect. No full inspection of 1356 screenshots, no claim of actual native behavior.
## Corrective candidate
- c55f753, d326683: UX01 on both themes/three widths: distinct fixed frame and scrolling introduction, persistent footer with both actions and helper, compact icon/spacing, remove misleading chevrons from explanatory rows.
- a36f8da: UX23 on both themes/three widths: persistent explicit COPY summary next to action; existing detailed safety explanation retained.
- 0217151: runner adds fixed-frame visibility check for both UX01 actions and UX23 summary/primary action; retains all previous tests.
- f6b7e10: manifest version 0.4.1; all 10 board blobs and frame counts read back, total 452; only 12 representative frames changed across 3 boards. Repeat run #7 47500594319 triggered. Intermediate runs from sequential commits are not authoritative. No claim of successful v0.4.1 rendering until exact final run verified.
## Open
D06/D07 PASS for tested v0.4.0 baseline only; corrective candidate pending repeat, sampled visual review. Full visual audit, real 200% zoom, landscape/insets, touch, TalkBack, native technical gates and all scenario execution remain pending. UI DESIGN v1.0 not yet finalized. Main/approved UX unchanged. No Android programming, APK, publishing.
