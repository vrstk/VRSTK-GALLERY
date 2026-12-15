# VRSTK GALLERY — UI DESIGN v2.0 FINAL / UI REFINEMENT 0.1.1
2026-12-14 | Owner approved continuation after final design review | implementation not started

## Baseline and evidence
14 device screenshots from the owner's installed 0.1.0 Developer Preview confirm local folder connection, real photo thumbnails, opening a photo, button-based zoom and the four root screens. They do not prove gesture support, persistence, performance or full QA. The final generated design board is a visual reference, not a pixel-perfect specification, and all sample photos, counts, folder names and storage values are illustrative only. Do not copy these into production data or commit personal screenshots.

Previous Work report identifies a local commit 4af88c7 on phase-07/developer-preview. GitHub lookup of branch and commit failed (404 / 422) on 2026-12-14. Restore and verify the exact source used for the installed APK before modifying Android code; do not substitute the older inactive candidates in application-foundation or preview-viewer. Compare application ID, versionCode, versionName, signing certificate, manifest, and source/build evidence. Preserve installed data where update compatibility permits; never expose or commit signing secrets. If exact source cannot be recovered, report the blocker instead of claiming an upgrade. Existing security gates and strict dependency locking/verification remain in force. Main unchanged.

## Approved design direction
Content first. One contextual top app bar, no VRSTK GALLERY or Preview title in regular screens, no native duplicate ActionBar; app name remains in launcher/launch branding and About. Four root tabs: Галерея, Альбомы, Поиск, Файлы. Use icons with accessible text descriptions; selected destination visually distinct without color alone. A compact yellow floating plus action replaces the full-width Add button where a real add action is available. Retain approved functionality and Russian labels. Do not invent actions or render unavailable operations as functional.

Palette: #09090B, #18181B, #A1A1AA, #FAFAFA, #FACC15. Fira Sans 400 regular, 700 bold, 800 branding only; verify font source, license, packaged resources and Cyrillic. System/light/dark modes; light text/icon colors must meet contrast requirements, dark text on yellow. No dynamic color overriding brand tokens. Use standard system insets, edge-to-edge without obstructing controls, minimum 48dp touch targets. Proposed dimensions: 56dp contextual bar, 56dp FAB, 2–4dp tile gutters, 2–4dp tile corner radius; adjust for font scaling and screen size. No forced cropping in Justified or fit-mode viewer. These dimensions are implementation defaults, not separately approved measurements.

## 0.1.1 — UI refinement scope
UI01 Remove duplicate bars including Preview ActionBar; retain status/navigation insets. One screen title per root, compact accessible icons for existing actions. Viewer has its own back control and no application title.
UI02 Four labeled tabs, consistent vector icons, no text glyph substitutes, stable state when switching screens.
UI03 FAB plus replaces oversized full-width button; gallery and files open existing local-folder picker via an understandable menu. Albums/search only show the action if relevant and available.
UI04 Grid tiles prioritize photographs; uniform spacing, no heavy card border. Hide filenames by default in tile modes; list retains labels. Compact controls; no redundant All/Photo filters when their results are identical in a photo-only build. Folder choice is a scope, not a media type. Display actual count only when known.
UI05 Gallery status: compact loading/progress, actionable empty state, refresh and permission/error handling. Do not hide partial results or misstate that data is disconnected. No new file writes.
UI06 Empty Albums, Search, Files and Downloads screens explain actual availability. Show authorized folder name where available; no fabricated storage statistics or placeholder counts. Keep planned actions out of functional menus. Search UI compact; preserve already implemented behavior.
UI07 Viewer removes duplicate title and redundant chrome, maximizes aspect-fit image; keep existing accessible prev/next, zoom and slideshow controls reachable until gestures are implemented and tested. Use heart only for favorite when actual favorite storage exists. Do not add a delete action now. Any later destructive action requires explicit confirmation and authorization.
UI08 Settings expose available theme and view controls only. Correct About version and local access description; explain preview limitations without contradictory text. Verify Fira Sans, dark/light/system appearance and all bottom sheets.
UI09 Preserve local folder read grant, existing image loading, refresh, viewer navigation, zoom, slideshow, and supported search/layout behavior. Do not introduce cloud data access, network uploads, or file mutations. Do not claim persistence if it is not implemented.

## Subsequent increments (unchanged proposed roadmap)
0.1.2 Gallery & Viewer: Justified as primary, Grid and List retained; adaptive image sizes and aspect ratios; sorting; swipe next/previous at fit scale, pinch and double tap zoom, pan when zoomed, single tap show/hide panels; no gesture conflict; preserve button accessibility, orientation and selected item. Implement only with real authorized media and bounded memory. No duplicated favorite icons. 
0.2.0 Local Gallery: persistent index and thumbnail cache, settings and connected folder persistence, refresh without unnecessary full scan, large collection tests, revocation invalidates visible images/cache, safe recovery after process recreation. Later: albums/favorites, file manager, cloud, multimedia; not 0.1.1 scope.

## Acceptance and release gates
A01 Installed source baseline recovered and exact commit recorded; build tools and dependencies admitted under existing project policy. 
A02 Single top bar on four root screens, no title bar in viewer; status/navigation bars and accessibility font scaling tested.
A03 Compact FAB and bottom nav do not overlap content or system gesture area; tap targets and screen-reader labels verified.
A04 Real photos remain visible; folder picker, canceled selection, revoked grant, refresh, scrolling and opening an image verified. No personal content in CI logs or repository.
A05 Existing viewer previous/next, zoom, slideshow, back, return to gallery and selected layout/filter tested; unavailable controls absent.
A06 System/light/dark, Cyrillic font, contrast, overflow, modal dismissal and Android back tested; no clipping at enlarged font. 
A07 Truthful empty/loading/error screens and About; no mock counts or broken controls. 
A08 Build debug APK from isolated branch with verified strict graph, no production signing or publication; record commit, version, application ID, APK SHA256 and debug certificate fingerprint (not key); check upgrade compatibility. User device test on Redmi 15 is required before accepting 0.1.1. Do not mark tests passed without evidence.

## Implementation handoff
Recover source in original Work session and persist exact 0.1.0 source to a dedicated branch or source archive, excluding secrets and real personal media. Verify build baseline. Then branch for 0.1.1 from that source, implement UI01–09 in small commits, run regressions and build. No changes to main, no release, no replacement of the working APK until update/install compatibility is checked. Keep UI DESIGN v1.0 and technical specification history; this is a scoped approved visual refinement, not a new product or a blanket expansion of functional scope.
