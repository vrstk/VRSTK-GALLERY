# VRSTK GALLERY — SECURITY & NATIVE ACCEPTANCE v0.4.0
PHASE 06.3 | 2026-12-06 | Proposed acceptance cases only; every case NOT RUN.
## 1. Protocol
Keep all approved 93 F/T, 64 S/N, 19 AC, 34 ST, 48 UX and G01–13. This supplement refines G08–10, G13 and links D08–10/U10–12; not replacement of P01–P40 from 06.2 or earlier tests. Future authorized fixtures must be synthetic and isolated (no personal files, actual production secrets/signing keys or public private data). Test package/key separate from production. Record exact implementation/dependency/schema, OS/device/provider, initial state and known hashes, explicit action, fault point, resulting durable state, data/permissions and redacted evidence. Security tests use harmless sentinel names/values in private scope, verify their absence from public outputs; reports must not leak real secrets. No execution or APK authorized.
## 2. Cases
| ID | Gate | Acceptance criterion |
|---|---|---|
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
## 3. Native device matrix
Candidate API28,30,33,34,35,36,37 plus API29 for authentication compatibility; physical low/mid-range phone and tablet, emulator for deterministic failure paths. Actual dp/sp not browser px. Native automated Compose tests/accessibility checks plus manual TalkBack and Switch Access; automated semantics not proof of full accessibility. Compare against frozen UI v1.0/Design Package v0.4.1; do not silently edit design or substitute Android-only UI that changes approved behavior. If material mismatch, document deviation and seek owner approval. Browser QA #7 is evidence for static design only, not Android device results. G13/D08–10/U10–12 remain pending.
## 4. Decision register
- Mandatory locked library: privacy and safe lock tests must PASS; conditional encrypted storage and private portable backup disabled until crypto/recovery evidence. Exact dependencies and security audit remain open.
- No silent loss of excluded areas, history/positions, grants or active ledger. Unproven atomic restore blocks replacement.
- Signed update acceptance requires actual old/new test APK and device evidence after separate authorization. Exact package and key custody are owner decisions.
- All 42 Q cases are planned; no execution. All 13 G gates, dependency lock/security/license review and native/manual checks remain open. No Android programming, APK, workflows, publication or live account access in 06.3.
## Sources
https://developer.android.com/develop/ui/compose/accessibility/testing
https://developer.android.com/codelabs/basic-android-kotlin-compose-test-accessibility
Related technical documents in this branch.
