# VRSTK GALLERY — TECHNICAL ACCEPTANCE & IMPLEMENTATION ROADMAP v0.1.0
PHASE 06.0 | 2026-12-05 | Candidate plan; all technical/runtime tests NOT RUN.
## 1. Stage plan and authorization
| Stage | Work / deliverable | Exit condition |
|---|---|---|
| 06.0 | Technical architecture, stack proposal, module map, data/transfer, privacy/recovery/update, acceptance traceability | documentation cross-check; not feasibility proof |
| 06.1 | Compatibility/security/license audit, precise dependency/version matrix, proposed SDK/applicationId, schema/indexes/migrations and contracts | coherent version lock proposal, no unresolved unacknowledged incompatibility; no code/build without authorization |
| 06.2 | Provider, codec, scheduler and transfer feasibility protocols; evaluate SAF/Drive/Mail, G01–07,G11–12 | evidence or explicit capability limits accepted by owner; actual device/provider probes require separate approval |
| 06.3 | Security, recovery, update and native UI feasibility/acceptance design G08–10,G13,D08–10,U10–12 | threat review, backup/upgrade and native device protocols; no security certification from documentation |
| 06.4 | TECH SPEC v1.0, final ADRs, risk/deviation register and technical acceptance | explicit owner approval, open gates recorded as open; resolve blockers or agree scope before PHASE 07; separate authorization for implementation |
No Android programming, APK, publishing, changes to main/approved UX/UI, or build/CI workflows at this stage. Existing design-only authorization is not general build CI authorization. Runtime-dependent gates that cannot be exercised without code remain pending; technical acceptance of plan does not equal release readiness.
## 2. Implementation increments (future PHASE 07, separate approval)
| Increment | Deliverables and dependencies | Exit (future evidence) |
|---|---|---|
| A — foundation/local | composition root, native theme/navigation B, Room schema/migrations, authorized local SAF index, Paging, photo/GIF/video viewer, settings, first virtual album; early signing/update design, migration test plan | local vertical path, read-only scan, no source changes, offline/restart, Unicode, supported formats, UI responsive; G01/G04/G06/G11/G13 |
| B — library/files/search | A; logical albums and tags, physical folder operations, query rules, multi-selection, typed capability/error handling, virtual/physical separation; COPY/MOVE commands may become enabled only once transfer core of C is safe | album link/container vs location, search, cycle guard, invalid path/collision; no unsafe placeholder commands enabled |
| C — durable transfer/cloud/import | A/B; immutable plans, scheduler-independent journal, staging/verify/reconcile, local transfer then verified provider adapters, allowed import, remote playback | all supported bidirectional pairs and cloud-to-cloud; interrupted stage/unknown outcome, conflict, no unwanted overwrite or delete, limits and capability fallback; G02–07/G12 |
| D — smart/privacy/backup | A–C; exact duplicates, smart rules and conditional opt-in analysis; isolated locked library, conditional crypto, snapshot/restore | G08/G10/G11; no privacy leak, no blind replay; mandatory protection validated, conditional encryption only when proven |
| E — update/integration | A–D; authenticated metadata, APK validation, signed test upgrade/migration, recovery, integration and stabilization (update contract tested earlier, not postponed entirely) | G09, all 73 MUST and supported COND tests, explicit fallback/owner deviations, no unresolved critical defects; RC only after approval |
Proposed milestones 0.1–0.5 internal increments, not release dates or promised build versions. Version naming and versionCode monotonic registry decided in 06.1. All 12 modules retained for 1.0.0; OPTION not included absent explicit approval. PHASE 08 native acceptance and RC; PHASE 09 release separately approved.
## 3. Technical gates — exact approved requirements and proposed execution
| Gate | Required evidence (approved architecture) | Failure disposition | Status |
|---|---|---|---|
| G01 SAF | actual Android root grants, read/write/rename/list and revoked grant behavior | disable unsupported operation, agree scope | PENDING / NOT RUN |
| G02 Drive | actual tree access/read/write via SAF; if insufficient document OAuth fallback proposal and scopes | owner decision; cannot claim full integration | PENDING / NOT RUN |
| G03 Mail WebDAV | list/stat/create/upload/read/rename/delete isolated test fixtures, Unicode, limits, conditional mutation/resume | capability flags; block unsafe move | PENDING / NOT RUN |
| G04 playback | local/remote codec matrix, seek/range, GIF/AVIF, large/corrupt files and network loss | supported-format matrix and download fallback | PENDING / NOT RUN |
| G05 durable transfer | retry after interruption at each stage, partial write, finalization ambiguity, source change, same path, conflict | stop ambiguous operation, preserve originals | PENDING / NOT RUN |
| G06 performance | 2k/10k/100k entries, cold/warm, RAM, jank, battery, traffic, cache limits | tune budgets and record deviations | PENDING / NOT RUN |
| G07 scheduler | OS/version matrix, background, reboot, force-stop, notification, quotas | disclose restrictions; prove recovery | PENDING / NOT RUN |
| G08 backup | wrong secret, corrupt/incompatible archive, low disk, reinstall, failed migration | restore staged; no data loss; no blind destructive retry | PENDING / NOT RUN |
| G09 upgrade | signed old/new APK; wrong signer/digest, stale version, data migration, channel policy | reject unsafe updates; no release | PENDING / NOT RUN |
| G10 privacy | threat review, encryption format/key recovery, private index/cache/log isolation, lock/export tests | no claim of encrypted vault until validated | PENDING / NOT RUN |
| G11 data invariants | FK, transaction boundaries, ID continuity, overlapping roots, duplicate/album semantics, no cycles | resolve ambiguous relations without deletion | PENDING / NOT RUN |
| G12 import | permission/license and supported interface, benign fixture set, missing metadata and unsupported source | reject unsupported or unauthorized import | PENDING / NOT RUN |
| G13 UX | screen map, accessible actions, explicit destructive actions, themes, adaptation | iterate PHASE 04–05 before coding | PENDING / NOT RUN |
Test protocol: isolate nonproduction test account/folder and benign synthetic fixtures; grant minimum rights; record OS/device/provider/app build, exact commit and dependency lock, steps, initial/final file hash and IDs, DB references, grants, actual vs expected, redacted logs/screenshots; clean only owned fixtures with explicit permission. No real user collection or credentials in repository. API matrix candidate 28,30,33,34,35,36,37 (emulator + real low/mid-range phone and tablet, owner device if agreed); emulator not evidence of OEM codec, battery or Drive provider behavior. Test background/notification denial, process kill, reboot, force-stop then explicit reopen, revoked permission, identity switch, storage/network failure, interrupted commit/mutation and every verification grade. 2k/10k/100k entries; proposed cached first grid p95 ≤2s and jank <5%, zero ANR/unexplained full rescan; measure at least 30 cold/warm runs per agreed profile, RAM/cache/bytes/thermal and battery; budgets provisional, report sample sizes/device methodology. Zero unintended deletion/overwrite and privacy leak non-negotiable; do not lower safety criteria to pass. 
## 4. Future CI and quality gates
Only after explicit implementation/CI authorization: pinned wrapper/dependencies, read-only PR permissions, secret scanning/SBOM/license and dependency review, deterministic JVM tests/Android lint, Room schema/migration tests, instrumented UI/geometry/semantics and benchmark/device matrix, artifact provenance and redacted reports; separate signing job restricted to explicit owner-approved environment, no secrets on untrusted PR, no automatic release/merge, test-signed fixtures separate. Signed upgrade, real provider tests and TalkBack require device evidence, not merely CI green. Existing UI QA #7 is a distinct static browser test, not Android test. Production signing/release not authorized.
## 5. Requirement-to-implementation traceability (93)
Every approved F matched to exact T and priority; increment is primary implementation window (cross-cutting gates extend to final integration); group gate references are conservative, not substitute for exact individual test. No test execution. OPTION remains uncommitted; status NOT IN SCOPE unless explicitly authorized; COND requires actual capability/fallback and accepted restriction. MUST requires PASS before release.
| Requirement | Priority | Test | Feature | Increment | Relevant gates | Current status |
|---|---|---|---|---|---|---|
| F01-01 | MUST | T01-01 | M01 | A | G01,G06,G13 | NOT RUN |
| F01-02 | MUST | T01-02 | M01 | A | G01,G06,G13 | NOT RUN |
| F01-03 | MUST | T01-03 | M01 | A | G01,G06,G13 | NOT RUN |
| F01-04 | MUST | T01-04 | M01 | A | G01,G06,G13 | NOT RUN |
| F01-05 | MUST | T01-05 | M01 | A | G01,G06,G13 | NOT RUN |
| F01-06 | MUST | T01-06 | M01 | A | G01,G06,G13 | NOT RUN |
| F01-07 | MUST | T01-07 | M01 | A | G01,G06,G13 | NOT RUN |
| F01-08 | OPTION | T01-08 | M01 | A | G01,G06,G13 | NOT IN SCOPE |
| F02-01 | MUST | T02-01 | M02 | B | G11,G13 | NOT RUN |
| F02-02 | MUST | T02-02 | M02 | B | G11,G13 | NOT RUN |
| F02-03 | MUST | T02-03 | M02 | B | G11,G13 | NOT RUN |
| F02-04 | MUST | T02-04 | M02 | B | G11,G13 | NOT RUN |
| F02-05 | MUST | T02-05 | M02 | B | G11,G13 | NOT RUN |
| F02-06 | MUST | T02-06 | M02 | B | G11,G13 | NOT RUN |
| F02-07 | MUST | T02-07 | M02 | B | G11,G13 | NOT RUN |
| F02-08 | OPTION | T02-08 | M02 | B | G11,G13 | NOT IN SCOPE |
| F02-09 | OPTION | T02-09 | M02 | B | G11,G13 | NOT IN SCOPE |
| F03-01 | MUST | T03-01 | M03 | B/C | G01–03,G05,G11 | NOT RUN |
| F03-02 | COND | T03-02 | M03 | B/C | G01–03,G05,G11 | NOT RUN |
| F03-03 | MUST | T03-03 | M03 | B/C | G01–03,G05,G11 | NOT RUN |
| F03-04 | COND | T03-04 | M03 | B/C | G01–03,G05,G11 | NOT RUN |
| F03-05 | MUST | T03-05 | M03 | B/C | G01–03,G05,G11 | NOT RUN |
| F03-06 | MUST | T03-06 | M03 | B/C | G01–03,G05,G11 | NOT RUN |
| F03-07 | COND | T03-07 | M03 | B/C | G01–03,G05,G11 | NOT RUN |
| F03-08 | COND | T03-08 | M03 | B/C | G01–03,G05,G11 | NOT RUN |
| F04-01 | MUST | T04-01 | M04 | A/C | G01–04,G06 | NOT RUN |
| F04-02 | COND | T04-02 | M04 | A/C | G01–04,G06 | NOT RUN |
| F04-03 | COND | T04-03 | M04 | A/C | G01–04,G06 | NOT RUN |
| F04-04 | MUST | T04-04 | M04 | A/C | G01–04,G06 | NOT RUN |
| F04-05 | MUST | T04-05 | M04 | A/C | G01–04,G06 | NOT RUN |
| F04-06 | COND | T04-06 | M04 | A/C | G01–04,G06 | NOT RUN |
| F04-07 | COND | T04-07 | M04 | A/C | G01–04,G06 | NOT RUN |
| F05-01 | MUST | T05-01 | M05 | C | G05,G12 | NOT RUN |
| F05-02 | COND | T05-02 | M05 | C | G05,G12 | NOT RUN |
| F05-03 | MUST | T05-03 | M05 | C | G05,G12 | NOT RUN |
| F05-04 | MUST | T05-04 | M05 | C | G05,G12 | NOT RUN |
| F05-05 | MUST | T05-05 | M05 | C | G05,G12 | NOT RUN |
| F06-01 | MUST | T06-01 | M06 | C | G05,G07 | NOT RUN |
| F06-02 | COND | T06-02 | M06 | C | G05,G07 | NOT RUN |
| F06-03 | MUST | T06-03 | M06 | C | G05,G07 | NOT RUN |
| F06-04 | MUST | T06-04 | M06 | C | G05,G07 | NOT RUN |
| F06-05 | MUST | T06-05 | M06 | C | G05,G07 | NOT RUN |
| F06-06 | MUST | T06-06 | M06 | C | G05,G07 | NOT RUN |
| F06-07 | MUST | T06-07 | M06 | C | G05,G07 | NOT RUN |
| F06-08 | MUST | T06-08 | M06 | C | G05,G07 | NOT RUN |
| F06-09 | MUST | T06-09 | M06 | C | G05,G07 | NOT RUN |
| F06-10 | COND | T06-10 | M06 | C | G05,G07 | NOT RUN |
| F06-11 | MUST | T06-11 | M06 | C | G05,G07 | NOT RUN |
| F07-01 | MUST | T07-01 | M07 | B/D | G06,G11 | NOT RUN |
| F07-02 | MUST | T07-02 | M07 | B/D | G06,G11 | NOT RUN |
| F07-03 | MUST | T07-03 | M07 | B/D | G06,G11 | NOT RUN |
| F07-04 | MUST | T07-04 | M07 | B/D | G06,G11 | NOT RUN |
| F07-05 | COND | T07-05 | M07 | B/D | G06,G11 | NOT RUN |
| F07-06 | MUST | T07-06 | M07 | B/D | G06,G11 | NOT RUN |
| F07-07 | MUST | T07-07 | M07 | B/D | G06,G11 | NOT RUN |
| F08-01 | MUST | T08-01 | M08 | A/C | G04,G13 | NOT RUN |
| F08-02 | MUST | T08-02 | M08 | A/C | G04,G13 | NOT RUN |
| F08-03 | MUST | T08-03 | M08 | A/C | G04,G13 | NOT RUN |
| F08-04 | MUST | T08-04 | M08 | A/C | G04,G13 | NOT RUN |
| F08-05 | COND | T08-05 | M08 | A/C | G04,G13 | NOT RUN |
| F08-06 | MUST | T08-06 | M08 | A/C | G04,G13 | NOT RUN |
| F08-07 | MUST | T08-07 | M08 | A/C | G04,G13 | NOT RUN |
| F08-08 | OPTION | T08-08 | M08 | A/C | G04,G13 | NOT IN SCOPE |
| F09-01 | MUST | T09-01 | M09 | D | G10,G13 | NOT RUN |
| F09-02 | MUST | T09-02 | M09 | D | G10,G13 | NOT RUN |
| F09-03 | MUST | T09-03 | M09 | D | G10,G13 | NOT RUN |
| F09-04 | MUST | T09-04 | M09 | D | G10,G13 | NOT RUN |
| F09-05 | COND | T09-05 | M09 | D | G10,G13 | NOT RUN |
| F09-06 | MUST | T09-06 | M09 | D | G10,G13 | NOT RUN |
| F09-07 | MUST | T09-07 | M09 | D | G10,G13 | NOT RUN |
| F10-01 | MUST | T10-01 | M10 | D/E | G08,G10 | NOT RUN |
| F10-02 | MUST | T10-02 | M10 | D/E | G08,G10 | NOT RUN |
| F10-03 | COND | T10-03 | M10 | D/E | G08,G10 | NOT RUN |
| F10-04 | MUST | T10-04 | M10 | D/E | G08,G10 | NOT RUN |
| F10-05 | MUST | T10-05 | M10 | D/E | G08,G10 | NOT RUN |
| F10-06 | MUST | T10-06 | M10 | D/E | G08,G10 | NOT RUN |
| F10-07 | MUST | T10-07 | M10 | D/E | G08,G10 | NOT RUN |
| F11-01 | MUST | T11-01 | M11 | A–E | G06,G08,G10,G13 | NOT RUN |
| F11-02 | MUST | T11-02 | M11 | A–E | G06,G08,G10,G13 | NOT RUN |
| F11-03 | MUST | T11-03 | M11 | A–E | G06,G08,G10,G13 | NOT RUN |
| F11-04 | MUST | T11-04 | M11 | A–E | G06,G08,G10,G13 | NOT RUN |
| F11-05 | MUST | T11-05 | M11 | A–E | G06,G08,G10,G13 | NOT RUN |
| F11-06 | MUST | T11-06 | M11 | A–E | G06,G08,G10,G13 | NOT RUN |
| F11-07 | MUST | T11-07 | M11 | A–E | G06,G08,G10,G13 | NOT RUN |
| F11-08 | MUST | T11-08 | M11 | A–E | G06,G08,G10,G13 | NOT RUN |
| F12-01 | MUST | T12-01 | M12 | A/E | G09 | NOT RUN |
| F12-02 | MUST | T12-02 | M12 | A/E | G09 | NOT RUN |
| F12-03 | MUST | T12-03 | M12 | A/E | G09 | NOT RUN |
| F12-04 | MUST | T12-04 | M12 | A/E | G09 | NOT RUN |
| F12-05 | MUST | T12-05 | M12 | A/E | G09 | NOT RUN |
| F12-06 | MUST | T12-06 | M12 | A/E | G09 | NOT RUN |
| F12-07 | MUST | T12-07 | M12 | A/E | G09 | NOT RUN |
| F12-08 | OPTION | T12-08 | M12 | A/E | G09 | NOT IN SCOPE |
Use all 16 S,48 N and 19 AC,34 ST from approved rules and acceptance, 48 UX and D08–D10/U10–U12 as linked acceptance obligations. Before technical freeze refine per-test module/gate/fixture and per-device budgets, verify each approved default and failure reason. PASS/FAIL/BLOCKED/NOT RUN recorded with evidence; BLOCKED not PASS. Release gate requires no open critical risks and explicit approval of all permitted deviations.
