# VRSTK GALLERY — Gallery & Viewer 0.1.2
2026-12-15 | Increment in development | not built
## Baseline
Installed 0.1.1 (22 user screenshots, visual acceptance only). GitHub baseline 105c5297cf766e885d6cbde6c1e1121031328826; separate branch phase-07/gallery-viewer-0.1.2. Preserve package ru.vrstk.gallery.dev, previous read-only local folder grant, data paths, strict locking and verification, licensed Fira Sans, root tabs and compact contextual bars. No real cloud data, destructive operations, publishing, or production signing. Main and previous preview branches unchanged.
## Scope and acceptance
GV01 Adaptive launcher icon, Mosaic concept selected as proposed implementation default; black geometric tiles on #FACC15, API 26+ adaptive and API 33+ monochrome. Test masking, themed icon, launcher label and actual APK resources on device.
GV02 Explicit neutral bottom sheet surface and contrast-aware selection indicators (yellow in dark mode, dark indicator in light). Distinguish rejected picker selection from previously connected folder. Test cancellation, unsupported provider, denied grant, and previous-folder retention; do not broaden provider allowlist.
GV03 Justified layout, Grid and List retained; original proportions from verified image metadata; EXIF orientation, unknown/invalid sizes, bounded extremes, stable ordering and rows, narrow/wide viewport, lazy rendering, size control and optional filenames. Test deterministic layout, no excessive decoding, no forced crop in Justified.
GV04 Sorting by name, actual available date and byte size; explicitly distinguish import and modification time, unknown values last, deterministic tie break. Do not fabricate metadata. Preserve search and selection order.
GV05 Viewer: swipe at fit scale, single tap show/hide panels, pinch and double tap zoom, bounded pan while zoomed, accessible button alternatives, no gesture conflict, reset transform on item change, preserve selected item and slideshow. Fullscreen system bar behavior only after testing. Test portrait/landscape, tap/drag/pinch interplay and zoom during slideshow.
GV06 Improve thumbnail sharpness with viewport-sized bounded decoding and limited concurrency; avoid full-size loads for grid. On refresh retain only still-authorized data if same root, invalidate immediately on revocation, root change or stop. Never relax grant checks for smoothness. Test >1,442 synthetic images, permission loss, cancellation and repeated refresh. Persistent index/cache and large collection performance remain the next 0.2.0 increment.
GV07 Keep unavailable actions out of functional menus; consistent Russian labels, truthful states, long names ellipsized without losing accessible full name. Test all prior available actions and light/dark/system, normal and enlarged fonts.
## Current changes (source only)
- ef04c79: sheet surface and radio contrast.
- 11c3050: picker cancellation and rejection message.
- e9bd39a through dc4bb42: adaptive icon XML and debug manifest references.
- 56d2dac: single-tap viewer controls with accessible semantic action; system bars not hidden.
- f2a851d: slideshow tick no longer depends on old zoom equality; callbacks scoped to current window.
All nine modified/new source/resource files read back; reference/string checks passed. No native compile, Android resource linking, gesture test or performance measurement performed. SDK and Gradle unavailable in this session. GV01/02/05 partially implemented pending native verification; remaining items open. Existing version remains 0.1.1 until a verified build candidate is prepared.
## Release gate
Use original admitted build environment and exact source commit. Preserve versionCode monotonicity (next candidate 3), versionName 0.1.2, certificate continuity; no secrets in repository. Strict dependency replay, regression suites, resource verification, debug build, SHA256 and certificate comparison, actual upgrade/install and Redmi 15 device QA. Do not assert new APK or test success without evidence.
