# VRSTK GALLERY — TECHNICAL ACCEPTANCE & IMPLEMENTATION ROADMAP v1.0
PHASE 06.4 | 2026-12-06 | Candidate for approval. Actual Android tests NOT RUN.
## 1. Release scope and status
93 exact F/T pairs (73 MUST,15 COND,5 OPTION). All MUST retain priority and need actual acceptance evidence before release; supported COND require proof and explicit unsupported limits, OPTION not included absent approval. 82 supplemental P/Q protocols cover all 13 G gates, not replacements for F/T or 64 S/N. No runtime tests, no builds, no provider connection, no native screenshots. Browser UI QA #7 is historical design evidence only. Approval of this specification and permission to execute a limited next increment are separate from implementation/release acceptance. An open gate does not authorize an unsafe feature.
## 2. Future implementation sequence (requires separate authorization)
| Increment | Work | Admission and exit gates |
|---|---|---|
| 07.0 — Foundation feasibility | Verify version candidates/coordinates, exact resolved graph, stable compatibility, wrapper/checksum, dependency lock/verification, SBOM/licenses/CVE applicability; project boundaries, test package proposal; synthetic local fixtures only | Explicit authority for scaffold/dependency resolution/build/CI as applicable; record resolution or blocker before code dependent on it; no signing/release |
| A — Local foundation | Native theme/navigation B, Room schema/migrations, authorized local SAF index, paging, viewer/settings; initial update/migration contract | G01/G04/G06/G11/G13 applicable evidence; no original changes during scan, no cloud or unsafe operations implied |
| B — Library/files/search | A; virtual albums/links, tags, search, folder capabilities and selection | G11/G13 plus safe eligible local file commands; physical copy/move only enabled after C safety proof |
| C — Transfer/cloud/import | A/B; immutable ledger, verified local copy/move first, provider adapter conformance, allowed import and remote playback | G02–07/G12; proof of actual provider capabilities and each supported pair; explicit owner scope decision for mandatory blocks; no unsafe delete |
| D — Privacy/smart/backup | A–C; exact duplicates, smart rules, conditional local analysis F07-05 (user opt-in, supported capability; not OPTION), mandatory isolated locked library, conditional crypto, staged recovery | G08/G10/G11; no privacy leak, no plaintext fallback or lost excluded areas |
| E — Integration/update | A–D; trusted metadata, verified test APK upgrade and migration, recovery, integration/stabilization | G09 and all applicable F/T/P/Q and UX gates; zero unresolved critical risks |
| PHASE 08 — Native acceptance | Full matrix, manual review, performance, security, provider/device and RC verification | all MUST passed and supported COND demonstrated; unresolved mandatory capability requires owner change decision, not PASS; RC separate |
| PHASE 09 — Release | owner-approved distribution/signing, reproducible artifact/provenance, rollout/recovery documentation | explicit publication authorization; main merge separately authorized |
Initial A–E milestone labels provisional, not build/version promises. Do not equate G13's historical pre-coding design review with native proof; design approved with open checks, native evidence carried into A–E and PHASE08 only on explicit approval of that plan. No production feature activation until its prerequisite evidence; exact increment ownership trace below.
## 3. Technical gate matrix
| Gate | Approved evidence | Failure disposition | Responsible | Supplemental cases | Status |
|---|---|---|---|---|---|
| G01 SAF | actual Android root grants, read/write/rename/list and revoked grant behavior | disable unsupported operation, agree scope | M03/M04 | P01, P02, P03, P04 | PENDING / NOT RUN |
| G02 Drive | actual tree access/read/write via SAF; if insufficient document OAuth fallback proposal and scopes | owner decision; cannot claim full integration | M04 | P05, P06, P07 | PENDING / NOT RUN |
| G03 Mail WebDAV | list/stat/create/upload/read/rename/delete isolated test fixtures, Unicode, limits, conditional mutation/resume | capability flags; block unsafe move | M04 | P08, P09, P10, P11, P12, P13 | PENDING / NOT RUN |
| G04 playback | local/remote codec matrix, seek/range, GIF/AVIF, large/corrupt files and network loss | supported-format matrix and download fallback | M08 | P14, P15, P16, P17 | PENDING / NOT RUN |
| G05 durable transfer | retry after interruption at each stage, partial write, finalization ambiguity, source change, same path, conflict | stop ambiguous operation, preserve originals | M06 | P18, P19, P20, P21, P22, P23, P24, P25, P26, P27, P28, P29 | PENDING / NOT RUN |
| G06 performance | 2k/10k/100k entries, cold/warm, RAM, jank, battery, traffic, cache limits | tune budgets and record deviations | M01/M07 | P30, P31 | PENDING / NOT RUN |
| G07 scheduler | OS/version matrix, background, reboot, force-stop, notification, quotas | disclose restrictions; prove recovery | M06 | P32, P33, P34, P35 | PENDING / NOT RUN |
| G08 backup | wrong secret, corrupt/incompatible archive, low disk, reinstall, failed migration | restore staged; no data loss; no blind destructive retry | M10 | Q16, Q17, Q18, Q19, Q20, Q21, Q22, Q23, Q24 | PENDING / NOT RUN |
| G09 upgrade | signed old/new APK; wrong signer/digest, stale version, data migration, channel policy | reject unsafe updates; no release | M12 | Q25, Q26, Q27, Q28, Q29, Q30, Q31, Q32, Q33, Q34 | PENDING / NOT RUN |
| G10 privacy | threat review, encryption format/key recovery, private index/cache/log isolation, lock/export tests | no claim of encrypted vault until validated | M09 | Q01, Q02, Q03, Q04, Q05, Q06, Q07, Q08, Q09, Q10, Q11, Q12, Q13, Q14, Q15 | PENDING / NOT RUN |
| G11 data invariants | FK, transaction boundaries, ID continuity, overlapping roots, duplicate/album semantics, no cycles | resolve ambiguous relations without deletion | M02/core:database | P36, P37 | PENDING / NOT RUN |
| G12 import | permission/license and supported interface, benign fixture set, missing metadata and unsupported source | reject unsupported or unauthorized import | M05 | P38, P39, P40 | PENDING / NOT RUN |
| G13 UX | screen map, accessible actions, explicit destructive actions, themes, adaptation | iterate PHASE 04–05 before coding | All UI | Q35, Q36, Q37, Q38, Q39, Q40, Q41, Q42 | PENDING / NOT RUN |
D08–D10, U10–U12 remain open; complete visual inspection of design and native actual contrast/focus/interaction/scale/rotation/touch/TalkBack, no substitution by 90 browser board tests. Include API28,29,30,33,34,35,36,37 candidates (29 for authentication; not every API tested by this document), physical low/mid-range phone/tablet plus emulator. Test actual account/provider only with isolated authorized fixtures; no real user collection or secrets. Benchmark 2k/10k/100k entries and 2k single folder; p95 cached first usable grid ≤2s and jank <5% provisional, ≥30 runs per profile, PSS/traffic/thermal/battery, no ANR or unexplained full rescan. Do not hide deviations.
## 4. F/T traceability (93)
Primary increment and gate group inherited from v0.1.0, refined by P/Q protocols above; group association is not a substitute for individual test outcome. Full exact test steps and expectations in approved FUNCTIONAL-ACCEPTANCE-v1.0.md.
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
## 5. Supplemental protocol register (82)
Detailed source protocols remain [P01–P40](STORAGE-TRANSFER-ACCEPTANCE-v0.3.0.md), [Q01–Q42](SECURITY-NATIVE-ACCEPTANCE-v0.4.0.md). All NOT RUN.
| Case | Gate | Acceptance |
|---|---|---|
| P01 | G01 | Select allowed local root, deny/cancel and reconnect; only granted subtree visible, no blanket permission |
| P02 | G01 | Persist grant/restart/revocation/moved root; no stale access or false absence |
| P03 | G01 | Unicode/case/path and overlapping roots; no identity collision or traversal |
| P04 | G01 | Read-only and write-capable roots, create/rename returned ID and no-clobber; actual capability recorded |
| P05 | G02 | Drive installed/not installed, tree picker and individual-only provider; report unsupported root honestly |
| P06 | G02 | Actual Drive root read/write, account switch/reconnect, no old-account metadata leak |
| P07 | G02 | Drive descriptors seek/pipe, provider offline, namespace identity and network-policy evidence |
| P08 | G03 | Mail TLS/app password, wrong credential and reconnect; no secret in logs/redirect |
| P09 | G03 | PROPFIND 0/1 and per-resource errors, Unicode/href bounds, incomplete listing remains partial |
| P10 | G03 | No-clobber conditional create and staging finalize, competing target creation; no overwrite |
| P11 | G03 | Strong/weak/no ETag, changed fixture and conditional deletion; fail closed if condition ignored |
| P12 | G03 | GET Range 206/200/416, changed revision, unsupported upload resume; no incorrect append |
| P13 | G03 | Quota/429/5xx/timeouts/207 partial, trash/restore/empty-only delete optional; actual evidence recorded |
| P14 | G04 | JPEG/PNG/WebP/GIF/AVIF profile and EXIF, corrupt/large media; bounded decode and honest support |
| P15 | G04 | Local video codec/container matrix, seek/position policy, preserve aspect |
| P16 | G04 | Cloud streaming, nonseekable stream and explicit download fallback; no forced download |
| P17 | G04 | Revoke access/network loss/revision change during playback, close streams and invalidate previews |
| P18 | G05 | All nine ordered source-target combinations (3x3), distinct roots; copy hashes, names, relative structure, original intact; unsupported pair documented |
| P19 | G05 | Unknown size vs unknown enumeration; no inclusion of later objects; fixed subset explicitly confirmed |
| P20 | G05 | ASK/KEEP_BOTH/SKIP, same-name same/different bytes, case collision and concurrent target change; no overwrite |
| P21 | G05 | Same object/descendant/ambiguous identity; rejected before mutation |
| P22 | G05 | Fault before/after each external mutation and DB checkpoint: reserve, copy, finalize, index, delete; reconcile, no blind replay |
| P23 | G05 | V0/V1/V2/V3, outgoing hash vs actual persisted readback and changed source; no invalid success/deletion |
| P24 | G05 | Destination changes in verification/delete window, source conditional mutation unavailable; block automatic deletion |
| P25 | G05 | Safe MOVE on isolated supported fixtures, prove current destination retention and source conditional deletion; preserve original otherwise |
| P26 | G05 | Folder new/skipped child or concurrent change, no recursive delete; retain unsafe directory |
| P27 | G05 | Pause/cancel/lock during request, unknown delete outcome, no subsequent mutation; accurate report |
| P28 | G05 | Stale worker lease/competing scheduler; no concurrent provider write and no blind cleanup |
| P29 | G05 | Retry budget per item, all skipped, partial success, unknown result precedence, 100% bytes before finalize; correct TR outcomes |
| P30 | G06 | 2k/10k/100k entries and 2k single folder; cold/warm grid, partial index, PSS/frame/traffic/thermal data |
| P31 | G06 | Cache pressure/unknown size/concurrent staging; pins separate; originals untouched |
| P32 | G07 | Android API28/30/33/34/35/36/37 matrix, background/notification denial and job quotas; honest stop reason |
| P33 | G07 | Wi-Fi to cellular incl. unmetered mobile, metered Wi-Fi, VPN and opaque provider; no unauthorized network bulk |
| P34 | G07 | Process kill/reboot/force-stop/reopen, durable attempts/lease; no guaranteed wake after force-stop |
| P35 | G07 | Two-file global concurrency across scheduler backends, changes at safe point, no multiplied retry budgets |
| P36 | G11 | Partial scan cannot mark missing; authoritative scoped scan, overlapping roots, account switch |
| P37 | G11 | Asset/location independence, revisions/digest invalidation, collection membership/cycle, Unicode query |
| P38 | G12 | User-selected permitted media/folder, read-only preview/cancel, preserve names and known dates |
| P39 | G12 | Unsupported or unauthorized source, malformed path/metadata; no auth bypass or writes |
| P40 | G12 | Optional naming preview, unknown source date, conflict and explicit immutable plan; no silent renaming |
| Q01 | G10 | Explicit VAULT setup, no secure credential, unsupported authenticator, canceled setup: no default PIN or data change |
| Q02 | G10 | Strong biometric / device credential API28/29 vs API30+ matrix; invalid auth, OS throttling, no bypass |
| Q03 | G10 | Manual lock, 1-minute idle, background, screen lock and system picker return; epoch invalid before public render |
| Q04 | G10 | Direct route/deep link, restored navigation, process death, stale auth callback; locked scope never opened |
| Q05 | G10 | Public gallery/album/search/count/history/jobs/log/notification excludes sentinel private data |
| Q06 | G10 | Inspect DB/WAL/temp/cache/thumbnail, recents and screen capture; no unintended private preview or plaintext in encrypted mode |
| Q07 | G10 | Lock while read/stream/decode and while mutation in flight; no new private mutation, reconcile unknown outcome without leak |
| Q08 | G10 | Hide/locked/encrypted distinctions; external original unchanged unless separately verified MOVE; no false crypto claim |
| Q09 | G10 | Encrypted file and metadata roundtrip, wrong key, truncation/reorder/swap/corrupt segments and AAD; fail closed |
| Q10 | G10 | Large encrypted media, authenticated seek, bounded memory, interrupted write; no plaintext in shared storage |
| Q11 | G10 | Enrollment change, credential reset, unavailable/hardware key and invalidation; recovery-required, no reset |
| Q12 | G10 | Explicit export/share, scoped temporary permission, cancellation, lock; outside copy warning and truthful persistence |
| Q13 | G10 | Private recovery key/rotation/reinstall and wrong recovery secret, failed rotation; no unrecoverable cleanup or silent plaintext |
| Q14 | G10 | Credential store, malformed origin/redirect, diagnostic preview; no raw credential in DTO, backup or logs |
| Q15 | G10 | OS cloud/device transfer backup and OEM behavior; sensitive state/keys excluded, no private public report |
| Q16 | G08 | Default portable manifest metadata/settings/ledger; history/media opt-in, private/cache/secrets/grants excluded |
| Q17 | G08 | Snapshot concurrent job and preferences changes; coherent durable generation or blocked snapshot |
| Q18 | G08 | Low disk, cancel, failed/unknown finalization; old data intact, only proven owned staging cleaned |
| Q19 | G08 | Corrupt/incompatible archive, bad hash, invalid FK/cycles, traversal/duplicate names/zip bomb; reject before commit |
| Q20 | G08 | Wrong protected archive secret, tampered manifest; authenticate before applying, public digest not authenticity |
| Q21 | G08 | Partial restore excludes history/media/private; preserve those categories and cross-relations or block |
| Q22 | G08 | Restore crash at each marker/stage/commit boundary, including ambiguous pointer; deterministic verified recovery |
| Q23 | G08 | Reinstall and restore portable records, current grants/account, no stale destructive authorization |
| Q24 | G08 | Migration failure, new generation has user writes, recovery without silently discarding them |
| Q25 | G09 | Stable signed metadata, signature mismatch, substituted key, stale/expired/replayed version; block unsafe candidate |
| Q26 | G09 | Wrong package/signer/lineage/channel/ABI/SDK, same or lower versionCode, malformed APK; reject |
| Q27 | G09 | Tampered/partial APK or changed staging after verification, redirect and resume; reverify exact bytes |
| Q28 | G09 | Notification permission denied, manual check available, no automatic download or install; explicit Wi-Fi action |
| Q29 | G09 | ST32 enabled and portable backup failed; system installer never opened |
| Q30 | G09 | ST32 disabled and local snapshot/checkpoint absent; still block install |
| Q31 | G09 | Fresh preflight invalidated by changed artifact/data/queue or insufficient disk, locked private preservation unknown |
| Q32 | G09 | System permission denied, installer cancellation/return, old version remains; no false success/auto relaunch |
| Q33 | G09 | Signed old→new test upgrade on supported API levels, signer lineage policy and migration continuity; verify actual installed version |
| Q34 | G09 | Failed migration/interrupted upgrade, RECOVERY_REQUIRED and verified forward recovery, no automatic downgrade/reset |
| Q35 | G13 | Actual Fira Sans 400/500/700/800 and Fira Code; Cyrillic, emoji, long filename, theme and font provenance |
| Q36 | G13 | Compact/medium/expanded actual dp widths, portrait/landscape/tablet, display cutout/insets, IME, split screen |
| Q37 | G13 | Default and large/200% font scaling on supported Android, display scaling, no lost labels/critical controls |
| Q38 | G13 | Touch targets ≥48dp where applicable, actual focus order/restore, keyboard and Switch Access; no gesture-only action |
| Q39 | G13 | TalkBack labels/roles/states, selected items, progress/unknown/error announcements, privacy after lock |
| Q40 | G13 | Light/dark/system change while task and selection active; preserve state, verify rendered contrast incl. overlay/pressed/focus |
| Q41 | G13 | Four roots + separate Add, per-root stack/anchor, system picker/installer back; modal and destructive cancel never confirms |
| Q42 | G13 | All 48 routes/applicable states and 64 scenarios, shared components and conditional restrictions; manual screenshots and native semantics |
## 6. Evidence and release controls
Result statuses NOT RUN, BLOCKED, FAIL, PASS, NOT APPLICABLE (COND with documented limitation and approval), NOT IN SCOPE (OPTION). Each PASS needs exact source/build/dependency/schema, OS/device/provider, steps, initial/final fixture identities/hashes, actual vs expected, redacted logs/screenshots and reproducible evidence; no private data in public output. Do not report a planned case, successful setup or source audit as runtime PASS. Mandatory failures cannot be marked NOT APPLICABLE without approved requirement change. Provider capability proof scoped and invalidated on change. Unknown mutation remains NEEDS_REVIEW. Zero unintended deletion/overwrite/private leakage non-negotiable. Future CI read-only scoped permissions, no secrets on untrusted PR, separate signing authorization; existing Phase05 workflow is not general CI permission. No APK/CI/publication authorized now.
## 7. Owner gate
Owner may approve technical direction, ADR proposals, open checks and bounded 07.0 plan; actual programming, dependency resolution, APK build, CI, provider/device tests, signing, distribution and merge require expressly stated authorization. For unresolved material feasibility/mandatory requirement constraints return to owner before enabling or reducing scope. All G gates remain open; no declaration of implementation readiness or release readiness.
