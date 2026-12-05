# VRSTK GALLERY — FUNCTIONAL SCREEN DESIGN v0.3.0
PHASE 05.2 | 2026-12-05 | Candidate static design, not UI approval.
## Baseline and deliverables
Approved UX v1.0, variant B; design tokens v0.1.0. No new functionality, changes to 93 F, 19 AC, 34 ST or 64 S/N. All examples synthetic, no personal media, real storage or credentials. All files static HTML with CSS and neutral inline SVG, no scripts/forms/remote assets.
| Board | Routes | Frames | Exact blob |
|---|---|---:|---|
| [Core Light v0.2.0](CORE-SCREENS-LIGHT-v0.2.0.html) | UX01/02/05/13/15/19/30/32 | 24 | adab6916742511a3bcbc018ccaf8d12dbc191dca |
| [Core Dark v0.2.0](CORE-SCREENS-DARK-v0.2.0.html) | same | 24 | 5d28450d78804e72d882e75bc1a3bcdad3eec94b |
| [Library](FUNCTIONAL-LIBRARY-v0.3.0.html) | UX03/04/06–12/14 | 60 | ce1a351da3c2e430b6250152b87475a8b34a23fe |
| [Storage / transfer](FUNCTIONAL-STORAGE-TRANSFER-v0.3.0.html) | UX16–18/20–26 | 60 | 927f6a7b135373a0763d2f0f4cff950de711d186 |
| [Access / tools](FUNCTIONAL-ACCESS-TOOLS-v0.3.0.html) | UX27–29/31/33–38 | 60 | 9d1b0b9cfe29720062f4d203b5ecce0028300a70 |
| [Recovery / system](FUNCTIONAL-RECOVERY-SYSTEM-v0.3.0.html) | UX39–48 | 60 | 3607a1e9086e0df7cfe767b82bc5175dc96d0177 |
| [Critical states](CRITICAL-STATES-v0.3.0.html) | V01–V20 supplemental states | 40 | 92321623f4929ee2a4dbccb04d0fac171a071401 |
288 unique baseline route × 2 theme × 3 width combinations (320×720, 412×892, 768×1024); 40 additional state variants at 412×892 only. 328 total frames, not 328 distinct screens or executed tests. The baseline uses one representative state per route, not every possible data state. UX48 displays a component collection, not a single product screen.
## Selected decisions and safety review
- UX03/04/06–12/14: separate logical membership, physical operations, history, metadata override, exact vs similar evidence, AND/OR filters. Read-only source blocks MOVE/delete in UX04 example.
- UX16–26: provider capability, unconnected clouds, immutable preview, destination constraints, COPY/MOVE, ASK/KEEP_BOTH/SKIP, unknown sizes, V1 blocks deletion, unknown outcome NEEDS_REVIEW.
- UX27–38: partial index/no false missing, offline pin distinct from cache, trash only conditional, aspect-safe slideshow, properties, scope-specific actions, default settings grouped, VAULT setup and isolated scope. Shared public B navigation and separate Add in UX06/08/10/12/16/27/28/29 following frozen prototype; no public nav in viewers/VAULT.
- UX39–48: explicit export warning, backup manifest, restore blocked when excluded areas not proven safe, preflight/snapshot/checkpoint, ST32 separate and enabled, no installer on signature failure, redacted diagnostic, separate cleanup/reset, 13 shared state presentations including stale and offline separately. System UI is described at OS boundary, not mimicked. Illustrative fixtures are independent; example verification labels do not imply real capability.
## Supplemental state register
| Variant | UX | Example |
|---|---|---|
| V01 | UX02 | Empty / no grants |
| V02 | UX02 | Partial index |
| V03 | UX02 | Revoked access |
| V04 | UX13 | Empty search |
| V05 | UX30 | Decode error |
| V06 | UX32 | Unsupported stream / explicit download |
| V07 | UX23 | MOVE confirmation |
| V08 | UX25 | Waiting network |
| V09 | UX25 | COPIED_SOURCE_RETAINED |
| V10 | UX25 | COMPLETED_WITH_ISSUES |
| V11 | UX26 | Name conflict |
| V12 | UX34 | Remove membership |
| V13 | UX34 | Delete physical location |
| V14 | UX34 | Remove offline copy |
| V15 | UX37 | Locked VAULT, no disclosures |
| V16 | UX39 | Protect object, mechanism not confirmed |
| V17 | UX42 | Conditional safe restore confirmation |
| V18 | UX44 | Signature verification failure |
| V19 | UX44 | Conditional preflight ready, system installer boundary |
| V20 | UX47 | Clear cache only |
Each is a static representative pair in light/dark. V17 and V19 are explicitly hypothetical successful preconditions; G08/G09/G10 remain pending. No real restore, crypto or installer.
## Source audit
After reading back all seven exact HTML blobs, 75/75 final source assertions passed:
- 9 per file × 7 = 63: expected frame count, unique IDs, known routes, basic balanced markup, local/static source, token-role values, absence of escaped markup in action labels; for baseline boards B navigation on matching routes and absence of public nav in viewers/VAULT; for state board no primary action on V16/V18 and destructive confirmation V13.
- 12 cross-file/content assertions: UX04 read-only block; UX25 V1; UX26 reconciliation; UX36 selected default values; UX37 no default PIN; UX41 manifest; UX42 blocked restore; UX44 blocked installer; UX48 13 shared states; complete 288 combinations; 40 unique critical pairs; frozen references unchanged.
Initial review detected malformed grouping / HTML escaped into labels in seven routes UX34/35/36/41/42/44/47 (42 frames). Rebuilt those groups/actions in commits 93bf313 and eaa7e42; final readback checks above passed. Previous navigation/state refinements 7707163, 494ba3e, e69f740. These are source assertions only, not a standards validator, rendering, actual behavior, accessibility or native tests.
## Pending PHASE 05.3
Rendered audit of all boards (layout/clipping, typography and actual Fira Sans/Fira Code, component states including focus/pressed/disabled, overlays, large text, narrow/wide and landscape, safe insets, thumb reach, visual consistency and contrast). Complete state coverage mapping against all 64 S/N, 19 AC, 34 ST and applicable states; add missing visual variants or shared component references, including separate folder rename and full per-setting detail as needed. Native touch/TalkBack, 200% zoom, actual providers, permission/recovery/crypto/update and G01–G13 remain open. No new GitHub Actions authorization for phase-05; existing UX-only workflow restricted to phase-04. Do not treat 1725 prior browser checks as UI design QA. No final UI approval yet. Main unchanged; no Android programming, APK, publication or release.
