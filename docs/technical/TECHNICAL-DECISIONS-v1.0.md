# VRSTK GALLERY — TECHNICAL DECISIONS & RISK REGISTER v1.0
PHASE 06.4 | 2026-12-06 | Proposed ADR package; not owner approval.
## Decision register
All choices below are candidates for the owner review of TECH SPEC v1.0. "Accept proposal" means authorize direction and stated constraints only; not certify actual capability. Previously approved product requirements remain unchanged. No implementation authority implied.
| ID | Proposed decision | Alternative rejected/deferred | Rationale / proof needed |
|---|---|---|---|
| TD01 | Native Kotlin/Compose, local-first, manual DI | WebView wrapper, mandatory backend/login, npm | Maintain UX, offline and module isolation; G13 |
| TD02 | API28 minimum, compile/target37; AGP9.4.1/Gradle9.6/JDK17/Kotlin2.5 candidates | AGP9.5 earlier draft; blindly newest | Verify exact graph and platform support before freezing; no compatibility override |
| TD03 | 10 physical modules, 12 feature owners, scoped ports | 12 independently built apps or global mutable service locator | Clear dependency direction; revise if build evidence warrants |
| TD04 | 31 proposed relational families, independent private store, explicit migrations | File-path IDs, destructive migration, arbitrary DB import | Preserve logical links, privacy and durable state; G08/G10/G11 |
| TD05 | SAF-first local/Drive, Mail HTTPS WebDAV, no OAuth by default | Broad access, implicit OAuth, unsupported provider claims | Minimum grants; verify actual root/account/capability G01–03 |
| TD06 | Bounded device-mediated relay, original names default, no silent overwrite | Unproven server-to-server, destructive mirror | Preserve originals and approved rules G05/G12 |
| TD07 | V3-only automatic source delete plus safe current-revision source mutation and retained destination proof | V2 delete in v1, check-then-delete race, recursive folder delete | Prefer data safety; if mandatory MOVE cannot meet proof, resolve owner scope decision G05 |
| TD08 | Durable ledger + single global scheduler authority; Wi-Fi-only bulk, no cellular fallback | Infinite background, blind retry, UNMETERED synonym | OS limits and opaque SAF route need proof G07 |
| TD09 | Native media with bounded decode, seek only supported, optional explicit download | Transcoding all media, forced downloads | Actual codec matrix G04 |
| TD10 | Mandatory locked library, separate private store; Keystore/system auth and vetted Tink candidate | Hide described as encryption, default PIN, custom crypto | G10; exact encrypted metadata/stream/recovery stack pending |
| TD11 | Versioned logical backup records, staged restore of selected area, retain old state | Auto merge, arbitrary SQLite import, absent category treated as deletion | G08/G11; exact format and commit durability pending |
| TD12 | Direct Stable signed update candidate via GitHub Releases, distinct metadata/APK signing trust, mandatory snapshot | Silent install, unsigned digest trust, automatic downgrade | G09; package/key/distribution decision needed |
| TD13 | Native UI uses frozen B/tokens/fonts; accessibility gates carried explicitly | Treat browser PASS as native PASS | G13, U10–12,D08–10 |
| TD14 | Performance targets provisional and measured before acceptance | Claim unmeasured speed; automatic pin eviction | G06, hardware/profile decisions and actual budget required |
## Owner choices to record at technical approval
O01 Accept SDK28/37 and proposed toolchain baseline as direction (not locked resolution); allow a compatible stable patch only with recorded evidence, no silent platform/scope change.
O02 Accept initial 10 physical modules and 31 table-family model for implementation planning, subject to schema and contract tests.
O03 Keep SAF-only Drive and no OAuth; if actual provider inadequate, return for owner decision. Accept conservative MOVE proof rule including V3-only deletion for v1 and destination-retention condition, not waiver of F03-03/F06-04.
O04 Accept device-mediated relay and fail-closed Wi-Fi policy. Metered Wi-Fi warning/confirmation and opaque provider network behavior unresolved; don't silently change ST12.
O05 Prefer OS device credential/strong biometric and isolated locked library; encryption and private portable recovery conditional; exact cryptographic dependencies/key recovery format not frozen. No production secrets.
O06 Confirm or revise proposed permanent package ru.vrstk.gallery and proposed direct Stable GitHub Releases channel; no signing or distribution authorization. If not confirmed, use only separate temporary test package when separately authorized.
O07 Accept staged logical backup direction; exact manifest/format, recovery and retention policy still require evidence. No automatic merge/destructive reset.
O08 Acknowledge all G01–13, U10–12, D08–10, full visual audit and compatibility/security/license checks as open. Authorize only specifically stated next work (if any), not a blanket release or production build.
## Risk register
| ID | Risk | Severity | Required mitigation / exit evidence | Owner / gate |
|---|---|---|---|---|
| RISK-01 | Drive provider lacks tree/write/account proof | High | Real isolated root capability matrix; conditional scope decision | CLOUD, G02 |
| RISK-02 | Mail conditional headers/no-clobber/seek/resume unsupported | High | Fixture tests, no unsafe writes/resume/delete | CLOUD, G03 |
| RISK-03 | OS background quota/force-stop/network routing | High | Bounded scheduler and network-path evidence; honest recovery limits | TRANSFER, G07 |
| RISK-04 | Data loss from race, unsafe deletion, ambiguous IO | Critical | Intent/receipt/reconcile, V3 plus both-side proof, no recursive delete | TRANSFER, G05 |
| RISK-05 | Private leakage/key loss | Critical | Scope/epoch guard, encrypted metadata/media/recovery evidence, explicit key-loss limits | VAULT, G08/G10 |
| RISK-06 | Malicious APK/failed migration | Critical | Signed metadata+artifact verification, test upgrade, snapshot and recovery | UPDATE, G09/G08 |
| RISK-07 | Slow large library/low memory/storage | High | Benchmarks, bounded paging/cache/decode, no original/pin eviction | GALLERY, G06 |
| RISK-08 | Scope growth | Medium | Preserve F priorities, new ADR/owner approval | Owner |
| RISK-09 | Unresolved dependency/toolchain/ABI/security/license | High | Actual locked graph, stable compatibility, CVE applicability and SBOM | Build owner |
| RISK-10 | Restore partial data loses excluded areas | Critical | Validated staged generations, crash tests and no commit if preservation unknown | BACKUP, G08/G11 |
| RISK-11 | Native UI mismatch/accessibility failure | High | Device/assistive test and manual review; explicit deviations | UI, G13/D08–10/U10–12 |
| RISK-12 | External sharing, auto-backup or diagnostic leak | High | Scope-limited sharing and exclusion tests; no plaintext secret | VAULT/SETTINGS, G10 |
All OPEN; severity is proposed, not measured probability. No critical risk accepted as harmless. Gate failure is BLOCKED/FAIL, not PASS; any mandatory scope reduction requires explicit product decision. Future acceptance requires actual evidence at increment and release gates.
