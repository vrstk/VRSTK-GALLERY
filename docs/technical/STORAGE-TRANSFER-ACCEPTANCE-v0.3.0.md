# VRSTK GALLERY — STORAGE & TRANSFER ACCEPTANCE PLAN v0.3.0
PHASE 06.2 | 2026-12-06 | Prospective tests only. All cases NOT RUN. No live credentials, devices or code authorized.
## Protocol
Use isolated owner-authorized folders containing only synthetic fixtures: empty files, 1 KiB, 1 MiB, 100 MiB, and large files up to an agreed safe quota; nested folders, empty folder, Unicode/emoji/case variants, duplicate names/content, mixed media, corrupt samples. Record fixture SHA-256, source/destination identities and relative names, revision, free space, provider/device/OS versions, grants, exact implementation commit, transition events, expected/observed results, redacted reports. No personal collection in fixtures. Deliberate fault injection and mutation only in owned fixtures and after authorization. No automatic cleanup beyond proven owned files. Use independently verified hashes for completed copies, check source and destination inventory after faults; missing/permission/unknown distinguished. Test local fakes first; real SAF/Drive/Mail separately; emulator does not prove actual provider capability. Baseline tests and user-approved F/T/S/N are not replaced.
## Proposed case register
| ID | Gate | Case and acceptance |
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
## Reporting
40 proposed cases, not test executions; P18 contains nine distinct ordered provider combinations and P22 expands per stage/fault boundary. Evidence must distinguish DOCUMENTED API, simulated fixture and verified actual provider/device. No aggregate PASS from documentary review. G01–07,G11,G12 pending; G08–10/G13 and earlier open checks unchanged. Mandatory requirement blocked by capability goes to owner decision; no silent downgrade or scope expansion. Before PHASE07 obtain approval for any executable feasibility tests and implementation; no APK, app code, CI or publication now.
