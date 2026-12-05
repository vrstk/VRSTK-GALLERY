# VRSTK GALLERY — CORE SCREEN DESIGN v0.2.0
PHASE 05.1 | 2026-12-05 | Static design candidate, not final approved UI.
## Baseline
Owner approved UX DESIGN/ACCEPTANCE v1.0, variant B and explicitly pending gates in UX-APPROVAL-v1.0.md. UI inherits UI DESIGN FOUNDATIONS / TOKENS v0.1.0; 93 F, 19 AC, 34 ST and 48 UX unchanged. No new functionality. Neutral geometric SVG fixtures only, no real files, provider calls, credentials, personal content or OS actions. No scripts or external resources.
## Deliverables
| Theme | File | Exact blob | Frames |
|---|---|---|---:|
| Light | [CORE-SCREENS-LIGHT-v0.2.0.html](CORE-SCREENS-LIGHT-v0.2.0.html) | adab6916742511a3bcbc018ccaf8d12dbc191dca | 24 |
| Dark | [CORE-SCREENS-DARK-v0.2.0.html](CORE-SCREENS-DARK-v0.2.0.html) | 5d28450d78804e72d882e75bc1a3bcdad3eec94b | 24 |
Three viewport frames per route/theme: 320x720, 412x892, 768x1024 CSS px. Actual Android dp/sp, font scaling and screen/inset sizes are not verified. Frame content scrolls separately from B navigation/action dock in source. Wide samples can scroll within the review board on narrow host screens. 320px two grid columns, 412px three, 768px four (compact/medium proposed); do not force columns if insufficient width. A real floating Add and rail are still visual/native proposals. Download raw HTML and open locally for review; no deployment. Static control samples are not functioning controls; board links only navigate its sections.
## Screen-specific design
| Route | Representative state | Contract and key components |
|---|---|---|
| UX01 | Clean start; no grants | C04/C14/C24; select allowed root, skip; no account requirement, read-only scan; OS picker is external |
| UX02 | Ready; nine synthetic public media | C01/C02/C03/C05/C09/C26; all filter, import date newest first, photo/video/GIF badges, type/name accessible labeling candidate; scrolling does not cover last row |
| UX05 | Two sample virtual albums | C06/C07/C26; collections, favorites, tags, smart albums, duplicate review, history off; no file duplication/physical removal implied |
| UX13 | Query "архитектура" | C08/C09; exact album result before partial file names, categories and filter entry; local authorized index only |
| UX15 | Local read-only root; both clouds unconnected | C14/C07; connection identity and capability, provider conditional; offline count zero; trash hidden without capability; full path in UX16/33 |
| UX19 | Open Add sheet | C11; import, virtual album, physical folder (blocked in current read-only root, explanation), connection and copy plan; dismiss/no mutation; background nav inactive |
| UX30 | First photo (1/9) | C19; no previous item, explicit next/zoom in/out/reset/fullscreen, info, favorite, slide show, actions; aspect preserved; return anchor specified in UX, not implemented |
| UX32 | Local video paused, 0:00/0:42 | C19/C16; synthetic 16:9 frame preserved; seek shown for supported fixture only; default position not remembered; no speed/PiP/repeat promise |
The illustrative snapshot is not exhaustive. For PHASE 05.2/05.3, extend with empty/partial/loading/offline/revoked access, unknown size/duration, unsupported codec/stream and download-to-play prompt, GIF/sideshow, selection, album/folder details, exact/partial/empty search, real capability labels, confirmation and every relevant UX48 state. Conditional actions remain gated; no blind retry or unsupported trash/seek/write. Keep public/private scope and safety rules from approved UX and FUNCTIONAL RULES; no new native components, permissions, integration or app settings.
## Source review (not browser QA)
Read back exact 2 HTML blobs; 24 unique route/width/theme entries each. 15 source assertions per theme, 30/30 PASS:
1. 24 unique frames; 2. complete route × width matrix; 3. token-role values match; 4. static local source/no scripts/forms/external URLs; 5. four roots with separate Add; 6. full-screen viewers no public nav, media meet; 7. photo boundary + zoom; 8. 16:9 video + position off; 9. onboarding read-only + skip; 10. conditional cloud/no trash; 11. folder creation blocked; 12. gallery density and import date sort; 13. history off; 14. exact/partial search labels; 15. basic balanced markup. This is source-level validation, not standards HTML validation, screenshots, accessibility test or browser rendering.
Review corrections before baseline: internal scrolling and stable dock/nav, previous control blocked at first photo, explicit zoom alternatives, 16:9 video art, hidden unsupported trash and explicit blocked folder creation. Exact rendering has NOT been verified; raw GitHub retrieval to local browser environment failed DNS. Fira Sans/Fira Code CSS declarations use local fonts/fallback; no font files or actual font validation. Existing QA workflow authorization applies only to phase-04/ux-design UX prototype; no new workflow in phase-05. Previous 1725/1725 does not validate these mockups.
## Gate
PHASE 05.1 candidate prepared, awaiting rendered review as part of 05.3 and owner UI approval. Next PHASE 05.2 remaining 40 UX route IDs and shared states (not 40 independent Activity). Keep open U10/U11/U12, G01–G13, manual visual/zoom/TalkBack/native/integration verification. Main unchanged; no Android programming, APK, publish, release or change to approved UX.
