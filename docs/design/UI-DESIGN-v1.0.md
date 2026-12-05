# VRSTK GALLERY — UI DESIGN v1.0
PHASE 05.3c | 2026-12-05 | Final design candidate for owner approval, NOT approved.
## 1. Baseline and authority
UX DESIGN / ACCEPTANCE v1.0 and navigation B are approved in [UX APPROVAL](../ux/UX-APPROVAL-v1.0.md). Approved architecture and FUNCTIONAL SPECIFICATION/RULES/ACCEPTANCE/AUDIT v1.0 remain authoritative. No new or removed functionality, changed priorities (73 MUST / 15 COND / 5 OPTION), setting defaults, providers, capabilities or security assumptions. Scope: visual design only. Where older design notes differ, this document and exact v0.4.1 manifest govern visual proposals; approved functional/UX contracts always prevail.
## 2. Visual identity
VRSTK technological minimalism: content first, clear hierarchy, restrained yellow accent for primary actions and selection. Brand primitives #09090B, #18181B, #A1A1AA, #FAFAFA, #FACC15. Light/dark/system (ST01 system default); no dynamic wallpaper recoloring by default (design proposal). Preserve media colors, state and scroll anchors across theme changes. Dark neutral backdrop for media viewers in either theme. Semantic status colors are supporting roles, not extra branding; icon/text/meaning/action alongside color. Light yellow is not readable standalone text on white; use dark amber text/outline and dark text on yellow. Refer to [UI TOKENS](UI-TOKENS-v0.1.0.json) and [CONTRAST AUDIT](UI-CONTRAST-AUDIT-v0.1.0.md) (80/80 calculated pairs, not all rendered combinations).
Fira Sans regular 400, medium 500, bold 700, extra bold 800 for wordmark; Fira Code 400 for technical identifiers/hashes. Actual font rendering verified for sampled text in three browsers; native package and complete glyph coverage pending. No new logo artwork/app launcher icon approval implied.
| Type | Target size / line (sp) | Weight |
|---|---|---:|
| Wordmark | 24 / context-dependent | 800 |
| Display | 32 / 40 | 700 |
| Screen heading | 24 / 32 | 700 |
| Section | 20 / 28 | 500 |
| Body | 16 / 24 | 400 |
| Secondary | 14 / 20 | 400 |
| Controls | 14 / 20 | 500 |
| Navigation | 12 / 16 | 500 |
| Caption | 12 / 16 | 400 |
| Technical Fira Code | 12 / 18 | 400 |
## 3. Geometry and navigation
Use adaptive dp/sp, not literal CSS pixel translation. 4dp spacing rhythm, compact/expanded padding 16/24dp, card radii 12–16dp, sheet 24dp, icons 24dp, touch target minimum 48dp, Add minimum 56dp, app bar/nav minimum 64/80dp with expansion as needed. Target 120/200/300ms nonessential motion with reduced-motion alternative. Material 3 component direction, not SDK/library commitment. 
Four labelled destinations: Галерея, Альбомы, Поиск, Файлы. Separate Add (extended FAB/dock candidate), not fifth destination. Toolbar downloads/menu; selection context replaces normal toolbar. Active root indicated by icon, label and container; navigation and Add do not obscure last row. Maintain per-root stack, scroll anchors and approved Back semantics. Viewers, isolated VAULT and modal/system flows have appropriate scoped navigation. No private information in public surfaces.
Gallery ST03 grid, ST04 auto, ST05 import-date newest first, ST06 file names A–Я; use actual available width. Proposed compact <600dp 2–3 columns based on fit, medium 600–839dp 4 columns, expanded ≥840dp 6 columns when possible; target minimum tile 96dp, gap 4dp. Rail/two-pane remain candidates subject to native validation, not proven by 768 CSS px static board. All layouts expand/scroll safely; no clipping or splitting navigation words. Larger text, true landscape, system/keyboard insets, TalkBack and touch require independent validation.
## 4. Screen and state registry
[QA MANIFEST v0.4.1](UI-QA-MANIFEST-v0.4.0.json) (filename retained, internal version 0.4.1) is exact visual baseline, ten pinned boards, 452 figures: 288 route/theme/width variants (48 routes × light/dark × 320×720/412×892/768×1024 CSS px), 100 supplemental state figures (V01–V50 × themes at 412×892), 12 settings panels, 52 component samples. Not 452 independent screens or functioning UI. Neutral synthetic data and media only.
| Board | Scope |
|---|---|
| [Core light](CORE-SCREENS-LIGHT-v0.2.0.html) / [Core dark](CORE-SCREENS-DARK-v0.2.0.html) | UX01/02/05/13/15/19/30/32 |
| [Library](FUNCTIONAL-LIBRARY-v0.3.0.html) | UX03/04/06–12/14 |
| [Storage & transfer](FUNCTIONAL-STORAGE-TRANSFER-v0.3.0.html) | UX16–18/20–26 |
| [Access & tools](FUNCTIONAL-ACCESS-TOOLS-v0.3.0.html) | UX27–29/31/33–38 |
| [Recovery & system](FUNCTIONAL-RECOVERY-SYSTEM-v0.3.0.html) | UX39–48 |
| [Critical states](CRITICAL-STATES-v0.3.0.html) / [Additional states](ADDITIONAL-STATES-v0.4.0.html) | V01–V50 representative negative and recovery states |
| [Settings detail](SETTINGS-DETAIL-v0.4.0.html) | 34 ST; protected settings after unlock only |
| [Component states](COMPONENT-STATES-v0.4.0.html) | 26 component families, visual variants |
[Component map](UI-COMPONENT-MAP-v0.1.0.md) and [UI traceability](UI-TRACEABILITY-v0.4.0.md) map 48 UX, 26 C, 19 AC, 34 ST and 64 S/N to approved requirements and representative designs. All 93 F remain traced through approved UX COVERAGE. Mappings are not runtime evidence. 
## 5. Final corrective decisions
UX01: separate scrollable introductory content from persistent footer; both Choose folder and Skip visible; no account requirement, read-only scan, no fake OS picker. UX23: persistent COPY consequence immediately before confirmation, detailed explanation in scrollable content. Do not copy this COPY summary into MOVE: explicit deletion consequences, scope and verification/authorization gate are mandatory. No change to behavior. QA #7 confirms both corrections in tested geometry and sampled screenshots.
Other critical design contracts: virtual membership/container distinct from physical location, cache and offline pin; show capability, identity and scope before action. Fixed selection and destination preview; no silent overwrite/delete. COPY keeps source; MOVE only after sufficient verified copy and revision/authorization checks. V0/V1 cannot justify delete, unknown result NEEDS_REVIEW, partial results truthful. Determinate progress only known totals; no success on mere 100% bytes. VAULT isolated, lock clears private surfaces; no unverified cryptography promise. Restore staging/checkpoint and exclusion preservation; APK preflight, required local snapshot and checkpoint independent of ST32, system installer explicit, no downgrade/reset promise. OS permission/share/install belong to system, not imitation. Approved FUNCTIONAL RULES and UX DESIGN define exact conditions.
## 6. Evidence and limits
[QA #7 final](UI-VISUAL-QA-RUN-07-FINAL.md): 90/90 board cases, 108/108 required visibility occurrences, 15/15 font probes, 1356 screenshot files. Exact v0.4.1 manifest 5bc78be47f0d7e3274366ee337e18c7dc112c790; tested commit f6b7e10c7fda08d6477da0b5533dd644bcd3ca89. Sampled 12 corrected 320px screenshots confirmed. No claim every screenshot inspected, exhaustive visual states, full WCAG/accessible focus, native font/glyph/device compliance, end-to-end outcomes or technical feasibility. Remaining D08–D10, U10–U12, G01–G13 explicitly open. 
## 7. Approval and handoff
Candidate for explicit owner approval, with [UI ACCEPTANCE v1.0](UI-ACCEPTANCE-v1.0.md). If approved with open gates, proceed only to PHASE 06 technical specification: resolve feasibility, native component/typography/iconography, theme/resource choices, device/accessibility acceptance, storage/queue/security/recovery/update technical contracts; track each gate and unresolved visual state. No Android programming, APK build, publication, main or approved UX changes. PHASE 07 requires separate technical approval and authorization.
