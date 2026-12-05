# VRSTK GALLERY — MODULE PLAN v0.1.0
PHASE 06.0 | 2026-12-05 | Proposed project topology, documentation only.
## 1. Physical Gradle boundaries
Prefer a modular monolith, not 12 independently built applications. 10 physical modules initially; 12 feature owners remain stable logical boundaries. Split only if dependency, privacy, test or build evidence warrants. No project scaffolding created now.
| Module | Type | Ownership | Direct allowed project dependencies |
|---|---|---|---|
| :core:model | Kotlin/JVM | IDs, immutable DTO, typed errors, scope, capabilities, revisions | none |
| :core:domain | Kotlin/JVM | ports, use cases, policies, job transition reducer, query/selection/verification contracts | model |
| :core:database | Android library | Room entities/DAO, query/relation constraints, migrations, durable journal, public/private database boundaries | model, domain |
| :core:storage | Android library | SAF, Mail WebDAV, internal staging/offline, controlled network and stream adapters | model, domain |
| :core:security | Android library | credentials, authorization/session, cryptographic/key adapter boundary | model, domain |
| :core:runtime | Android library | scheduler, transfer orchestration, index worker, preferences, backup/update coordinator, diagnostics | model, domain |
| :core:media | Android library | scoped image pipeline, metadata, video/preview/cache adapters | model, domain |
| :core:designsystem | Android library | immutable theme tokens, typography, shared Compose controls, semantics; no data access | model |
| :feature:ui | Android library | 12 feature packages and route registry; ViewModels, screen state mapping | model, domain, designsystem |
| :app | Android app | entry, navigation shell, lifecycle, system result dispatch, composition root only | all needed modules |
All implementation adapters satisfy domain ports; no adapter-to-adapter direct calls by default, inject dependencies via composition root. Database does not depend on storage/network; IO outside transactions. No feature-to-feature concrete references; route contracts and domain use cases handle cross-feature navigation/actions. Runtime coordinates ports, does not own UI or mutate DAO directly. Media may depend on controlled MediaReadPort, never import storage implementation. Tests use fakes and ports. No cyclic Gradle edges. Model and domain never depend on Android, Compose, SQL/HTTP classes or platform handles beyond opaque DTO.
## 2. Logical feature ownership
| Feature | UI route IDs (primary owner; shared routes cross-reference) | Domain / adapters | Acceptance |
|---|---|---|---|
| M01 GALLERY | UX01,02,03,04 | observe gallery, selection, index, previews | F01, G01/G06/G13 |
| M02 LIBRARY | UX05,06,07,08,09,10 | albums, links, tags, overrides, favorites/history | F02, G11 |
| M03 FILES | UX15,16,17,29,33,34 | folder tree, locations, scoped file commands via transfer/policy | F03,G01–03/G05 |
| M04 CLOUD | UX18,27,28 | connection/root identity, capabilities, scan/offline | F04,G01–04/G06 |
| M05 IMPORT | UX19,20,21,22 | authorized enumeration, preview, fixed selection/destination | F05,G05/G12 |
| M06 TRANSFER | UX23,24,25,26 | plan, item state, scheduler/ledger, verification | F06,G05/G07 |
| M07 SMART | UX11,12,13,14 | query, smart rules, candidates, local analysis opt-in | F07,G06/G11 |
| M08 PLAYER | UX30,31,32 | source handles, scoped playback/zoom/slideshow | F08,G04 |
| M09 VAULT | UX37,38,39 | private scope, unlock, lock/export | F09,G10 |
| M10 BACKUP | UX40,41,42 | consistent snapshot, staging/recovery | F10,G08/G10 |
| M11 SETTINGS | UX35,36,46,47,48 | defaults, safe reset, diagnostics, shared states | F11,G13 |
| M12 UPDATE | UX43,44,45 | signed release metadata, APK verification, system installer, migration gate | F12,G09 |
All 48 IDs assigned once for primary accountability; UX48 common component/state and OS boundary, not a feature screen in navigation. All 93 F mapped by F-prefix. Component IDs C01–C26 preserved by design system; cross-cutting scope/permission/confirmation and diagnostics policies owned by domain, no new capabilities invented.
## 3. UI engineering rules
Four roots and independent navigation back stacks, explicit add action/sheet. ViewModel per destination/context, stable ID route args only; no sensitive text/path/secret in route or saved state. Query paging with stable sort tie-breaker, selection freezes explicit IDs; durable operations remain visible independent of screen. Compose effects observe event IDs and acknowledge one-shot OS results, never auto-confirm mutation after recomposition. Revalidate actual scope on every read/command and discard late result after lock/session generation change. Viewer resolves selection anchor and neighbor by query snapshot, not entire library in memory. All visible states refer to UX48, and preserve explicit unknown/partial distinctions. Use Fira font resources with recorded OFL/versions/hash when authorized, not copied from QA artifacts; UI tokens exact approved roles, avoid substituting CSS px for dp/sp. Localized Russian strings, plural rules, Unicode filenames original. No fake Android picker/installer. Test actual scale, rotation, foldable/tablet and keyboard, TalkBack and lifecycle as required.
## 4. Planned source topology (not created)
app/; core/{model,domain,database,storage,security,runtime,media,designsystem}/; feature/ui/; gradle/libs.versions.toml; gradle/verification-metadata.xml; test fixtures under isolated test sources; docs/technical/. No file implementation now. Future test-only applicationId suffix separate from final app and no production credentials. One stable direct distribution variant candidate; no store publication assumed. Release and debug signing separated; stable package/versionCode registry approved before release. Dependency graph and Gradle project names subject to 06.1 review; no npm.
