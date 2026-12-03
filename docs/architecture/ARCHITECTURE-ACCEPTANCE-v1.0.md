# VRSTK GALLERY — ARCHITECTURE ACCEPTANCE v1.0
PHASE 02.2 | 2026-12-03 | Ready for owner review, not approved.
Scope: documentary architecture verification only. No app, device or live provider tests. Architecture approval and implementation acceptance are distinct.
## 1. Traceability
| Research requirement | Modules | Future acceptance case | Gates |
|---|---|---|---|
| R01 preserve structure and Unicode | FILES, CLOUD | A01 initial scan leaves original names/bytes intact; nested paths and emoji round-trip | G01–03 |
| R02 virtual collections | LIBRARY | A02 one asset in multiple albums, remove link without changing file | G11 |
| R03 single incremental index | GALLERY, CLOUD | A03 interrupted scan retains previous entries; completed scope alone marks missing; reopen without needless full scan | G01–03,G06 |
| R04 local/cloud media | GALLERY, PLAYER | A04 photo/GIF/video, orientation, seek, network loss and explicit fallback | G04 |
| R05 permitted import | IMPORT, TRANSFER | A05 owned fixture set, preview, choose destination, verify result, cancel safely | G05,G12 |
| R06 bidirectional copies | TRANSFER, CLOUD | A06 local↔each supported cloud and cloud↔cloud; interruption and conflict; no unintended deletion | G02–03,G05,G07 |
| R07 organization | LIBRARY, SMART | A07 user overrides automatic tags; exact duplicates as candidates; originals unchanged | G11 |
| R08 recovery | BACKUP, SETTINGS, UPDATE | A08 export/restore and signed upgrade preserve DB and links, safe reconciliation of jobs | G08–09 |
| R09 privacy | VAULT, all | A09 private results absent from normal search/cache/logs; secrets excluded | G10 |
| R10 accessible themes/navigation | GALLERY, SETTINGS, all UI | A10 light/dark/system, TalkBack, large text, screen adaptation | G13 |
| R11 in-app updates | UPDATE | A11 detect/download verified APK; wrong signer and corrupted APK rejected; OS confirmation | G09 |
## 2. Validation register
All below PENDING. PHASE 06 confirms supported contracts/constraints, using controlled non-production fixtures with authorization where needed; implementation-level acceptance runs in PHASE 07–08. No coding authorized by this document.
| Gate | Evidence required | Failure disposition |
|---|---|---|
| G01 SAF | actual Android root grants, read/write/rename/list and revoked grant behavior | disable unsupported operation, agree scope |
| G02 Drive | actual tree access/read/write via SAF; if insufficient document OAuth fallback proposal and scopes | owner decision; cannot claim full integration |
| G03 Mail WebDAV | list/stat/create/upload/read/rename/delete isolated test fixtures, Unicode, limits, conditional mutation/resume | capability flags; block unsafe move |
| G04 playback | local/remote codec matrix, seek/range, GIF/AVIF, large/corrupt files and network loss | supported-format matrix and download fallback |
| G05 durable transfer | retry after interruption at each stage, partial write, finalization ambiguity, source change, same path, conflict | stop ambiguous operation, preserve originals |
| G06 performance | 2k/10k/100k entries, cold/warm, RAM, jank, battery, traffic, cache limits | tune budgets and record deviations |
| G07 scheduler | OS/version matrix, background, reboot, force-stop, notification, quotas | disclose restrictions; prove recovery |
| G08 backup | wrong secret, corrupt/incompatible archive, low disk, reinstall, failed migration | restore staged; no data loss; no blind destructive retry |
| G09 upgrade | signed old/new APK; wrong signer/digest, stale version, data migration, channel policy | reject unsafe updates; no release |
| G10 privacy | threat review, encryption format/key recovery, private index/cache/log isolation, lock/export tests | no claim of encrypted vault until validated |
| G11 data invariants | FK, transaction boundaries, ID continuity, overlapping roots, duplicate/album semantics, no cycles | resolve ambiguous relations without deletion |
| G12 import | permission/license and supported interface, benign fixture set, missing metadata and unsupported source | reject unsupported or unauthorized import |
| G13 UX | screen map, accessible actions, explicit destructive actions, themes, adaptation | iterate PHASE 04–05 before coding |
## 3. Risk and ownership
RISK-01 Drive SAF inadequate (high; owner decides OAuth, PHASE 06); RISK-02 Mail protocol limitations (high; technical review and device tests); RISK-03 background OS limits (high; design recovery and tests); RISK-04 accidental data loss (critical; verification gates); RISK-05 private leakage/key loss (critical; security review and restore); RISK-06 compromised APK/migration failure (critical; signing and upgrade QA); RISK-07 large index slow (high; performance profiling); RISK-08 scope growth (medium; freeze baseline, separately approve changes). Technical reviewer and owner review outcomes before PHASE 07. No assertion that risks have been eliminated.
## 4. Documentary exit checklist
[x] 12 modules and boundaries consolidated
[x] entities and logical relationships specified
[x] provider contracts and limitations recorded
[x] durable transfer and index state rules specified
[x] threat model, backup and update design recorded
[x] R01–R11 traceable and technical gates registered
[ ] owner approves ARCHITECTURE v1.0 and proposed ADRs
[ ] subsequent technical gates validated (not PHASE 02 completion condition if explicitly accepted as pending)
[ ] functional, UX/UI and technical specifications approved (required before implementation)
PHASE 03 starts only on owner approval. PHASE 07 requires separate approval after all preceding design/technical gates; release separate.
