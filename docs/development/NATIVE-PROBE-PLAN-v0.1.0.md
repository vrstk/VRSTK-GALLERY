# VRSTK GALLERY — native feasibility probe and PHASE 07.1 proposal
2026-12-08 | PROPOSED / NOT RUN | no APK

## Authorization and boundaries
Owner authorized isolated diagnostic Kotlin/Compose/KSP/Room compilation without APK. This is a feasibility subtask of PHASE 07.0, not automatic admission or feature implementation. Existing source modules, main, CI, locks, verification metadata, approved design and architecture are unchanged. Fixtures in tools/foundation/native-probe/fixtures/ are intentionally outside every source set. No Android application plugin, Activity, signing config, real storage, network credential or release tasks in the proposed scratch project.

## Admission before execution (fail closed)
1. Resolve the 61 origin blockers with authorized tooling only. For AAR logical names require the exact pinned module metadata and matching artifact digest; for the compiler JAR require independently authenticated official provenance and identical SHA256. Existing rejection of the workflow modification is respected. No retries by alternate routes.
2. Current locksets cover resolution-only scope, not every compiler, Compose plugin, KSP processor or test classpath. Inventory every new resolvable configuration and plugin/buildscript graph. Obtain and independently review exact artifact and metadata hashes, origin and applicable license; maintain separate strict lockfiles and verification XML for the scratch configuration. Never extend the production inventory automatically; never run with verification disabled or lenient; stop on missing checksums, unknown coordinates, or unsupported repositories.
3. Review all executable dependencies, including reflect1.6.10 and reflect2.0.10; validate actual scopes and the official Kotlin security FAQ. Do not execute an unreviewed processor. Test any reflect upgrade as a separate pinned graph with reviewed provenance, not a global override. Both Kotlin metadata DoS advisories remain open even on current releases; use trusted synthetic inputs only.
4. Use a fresh isolated runner, verified JDK/Gradle wrapper/SDK and the same approved repositories; no publishing credentials, secrets or production data. Record tool versions and effective KGP/Compose/KSP/Room versions; confirm the exact resolved classpaths, not catalog strings. Do not run until all admission requirements for the executable probe are met.
5. Current chat container has Java and a Kotlin command but no Gradle or Android SDK configured/located. Do not substitute the unrelated installed Kotlin toolchain as evidence. Actual native compilation remains blocked by environment and preflight; no CI workflow added.

## Diagnostic acceptance matrix
| ID | Isolated test | Expected evidence |
|---|---|---|
| NP01 | JVM fixture, compiler 2.5.0, JVM target 17 | Nonempty class files; JVM_PROBE_PASS when executed with admitted runtime |
| NP02 | Android library-only module, AGP9.4.1 built-in Kotlin, compileSdk37.1/minSdk28 | Confirm effective Kotlin and compiler plugin; compiled ProbeScreen class |
| NP03 | Compose compiler matching effective Kotlin and current BOM | Successful composable lowering and compile; no fallback to stubs |
| NP04 | KSP2 applied, Room compiler and real entity/DAO/database annotations | Generated ProbeDatabase_Impl and DAO implementation, schema v1; compiled generated code |
| NP05 | Fresh second execution, identical reviewed dependency graph and artifact digests | Strict locking and verification pass; lock/metadata unchanged; schema and generated outputs compared (normalize only documented nonsemantic paths) |
| NP06 | KSP 2.3.15 alternate, only after independent admission of changed graph | Same NP01–05 criteria; no automatic adoption |
| NP07 | Task graph and output audit | Only reviewed configure/resource/symbol-processing/compile tasks; no assemble/package APK, bundle, install, sign, publish, dex or release; zero APK/AAB outputs |
All NP tests NOT RUN. Proposed task names compileKotlin, kspDebugKotlin, compileDebugKotlin must be discovered and dry-run inspected for the actual project; refuse unreviewed tasks. A test failure is evidence, never bypass it. Record logs, schemas, hashes, task graph and exact commit, no binary release output.

## Toolchain decision candidates
A: keep verified Gradle9.9.3 candidate and existing catalog; outside Kotlin2.5.0 fully supported Gradle range, requires positive native tests and owner-approved scoped exception.
B: commercial Gradle9.7.3 or9.6.3 patched versions fall within AGP9.4.1 minimum9.6 and Kotlin2.5.0 maximum9.8.1. Access/licensing not assumed; obtain owner choice and independent distribution verification. Not a complete security admission.
C: OSS Gradle8.14.7 plus AGP8.13.x and Kotlin2.5.0 could meet that specific Gradle advisory and documented range, but AGP8.13 supports at most API36.1; current target37/compile37.1 and AAR requirements conflict. Not authorized; would need substantial library/SDK redesign and new security audit.
D: future stable KGP with full support for patched Gradle; review vendor releases instead of using EAP. KSP2.3.15 is latest stable on 2026-12-08; prior report's 2.4.0 reference was a changelog link, not a verified stable release. KSP2.3.14 fixed the 2.3.13 concurrency regression. New KSP graph must be admitted independently.
Sources: https://kotlinlang.org/docs/gradle-configure-project.html ; https://github.com/gradle/gradle/security/advisories/GHSA-3cfg-jpcr-gfp3 ; https://developer.android.com/build/releases/agp-9-4-0-release-notes ; https://developer.android.com/build/releases/agp-8-13-0-release-notes ; https://github.com/google/ksp/releases ; https://kotlinlang.org/docs/security.html

## PHASE 07.1 — APPLICATION FOUNDATION (proposal, after 07.0 admission)
Preserve approved MASTER ROADMAP (07 DEVELOPMENT, 08 QA, 09 RELEASE). 07.1 is proposed first vertical increment, not a new release stage. Entry: signed-off FOUNDATION FEASIBILITY REPORT v1.0, reviewed toolchain and native compile evidence, owner approval of this plan. 07.1a activate only admitted dependencies in core:model/domain/designsystem and establish unit-test boundaries. 07.1b implement approved light/dark theme, Fira Sans licensing/packaging, color/type/spacing tokens and accessibility semantics. 07.1c navigation shell and synthetic placeholder screens based on approved UX/UI; no real media or cloud. 07.1d verification of modular boundaries, keyboard/focus, dark/light states, no feature data access; track all requirements by approved F/T IDs and preserve G/P/Q/U/D open tests until actual evidence. No APK unless separately authorized; first APK can be an incremental PHASE07 milestone, not a replacement for PHASE08 QA or PHASE09 release. No changes to master roadmap without approval.

## Closure
PHASE07.0 stays open pending origin, executable-graph verification, security, license/NOTICE audit, native integration and toolchain admission. No v1.0. Do not label source fixtures as a successful build.
