# VRSTK GALLERY — DEPENDENCY & COMPATIBILITY REVIEW v0.2.0
PHASE 06.1 | 2026-12-05 | Documentary candidate, not a resolved lockfile or build.
## Critical correction
The previous AGP 9.5.0 candidate supports API37 and Gradle9.6/JDK17, but JetBrains lists Kotlin Gradle Plugin 2.5.0 fully supported AGP range only through 9.4.1 (Gradle 8.14–9.8.1). This is a support-range mismatch, not a demonstrated build failure. Prefer AGP 9.4.1 with built-in Kotlin, explicit KGP 2.5.0 alignment subject to Android built-in compatibility checks. AGP9.4 supports API37. Gradle9.6.0 remains a candidate pending exact AGP9.4 compatibility confirmation. Do not mix independent plugin upgrades or apply kotlin-android alongside built-in Kotlin. JVM modules use Kotlin JVM aligned to the actual compiler; Compose compiler and serialization plugins same Kotlin version; KSP2 only. If exact dependency metadata requires a different supported combination, revise before implementation; do not override compatibility errors.
## Version register
All entries below are **candidates**, not a dependency resolution result. R=official released version/documentation observed; C=coordinate/compatibility pending; P=platform or BOM-managed; B=blocked selection. No dynamic version, release candidate or snapshot in baseline.
| Component | Candidate | Evidence state | Owner module |
|---|---|---|---|
| Android SDK | min28 / compile37 / target37 | P; API37 support documented, device behavior untested | app |
| AGP | 9.4.1 | R; conservative candidate | build |
| Gradle | 9.6.0 | C; verify AGP9.4 minimum and wrapper checksum | build |
| JDK | 17 | R; Kotlin2.5 compiler minimum; vendor/patch pin pending | build |
| Kotlin/KGP | 2.5.0 | R; built-in resolution pending | build/model/domain |
| Compose compiler / serialization plugin | 2.5.0 | C; match actual Kotlin compiler | build |
| KSP | 2.3.12 | R; Kotlin quickstart example; AGP and Room integration pending | database |
| Compose BOM | 2026.11.01 | R; stable mapping, no alpha override | designsystem/ui |
| Compose UI/foundation/runtime/material3 | BOM | P; verify exact BOM mapping | designsystem/ui |
| Navigation Compose | 2.10.2 | R | ui |
| Lifecycle | 2.11.1 | R | ui |
| Room runtime/compiler/testing | 2.8.4 | R; min23 documented for Room2.8 | database |
| Paging runtime/compose | 3.5.3 | R | database/ui |
| DataStore preferences | 1.3.0 | R | runtime |
| Media3 exoplayer/datasource | 1.11.1 | R | media |
| WorkManager runtime/testing | 2.12.0 | R | runtime |
| Biometric | 1.4.0 | R; APIs/behavior G10 | security |
| ExifInterface | 1.4.2 | R | media |
| Coil compose/gif | 3.6.2 | R; controlled scoped fetcher, no arbitrary URL loader | media/ui |
| Coroutines core/android/test | 1.11.0 | R; compiler metadata compatibility pending | domain/runtime |
| kotlinx.serialization-json | 1.13.0 | R; compiler metadata compatibility pending | runtime/storage |
| OkHttp/MockWebServer | 5.3.0 | C; documented coordinate, security/patch review mandatory | storage/test |
| Activity Compose / core-ktx / AndroidX test / benchmark | pending | B; verify exact compatible stable versions | app/test |
| Cryptography/DB encryption and APK verification library | pending | B; threat review G09/G10 before selection | security |
Room3 exists as a distinct family; don't migrate to Room3 merely because of higher number. Use established Room2 API proposal until review of migration and compatibility. Actual minimum SDK is maximum of all resolved dependency manifest/API requirements; do not raise min28 silently. Verify dependency metadata, Java bytecode/metadata, desugaring and minCompileSdk. Native libraries if any require ABI and 16KB page alignment testing. No app build, dependency resolution or vulnerability scan performed.
## Supply chain / license
Use google(), mavenCentral() and Gradle Plugin Portal only for approved plugin resolution, repository content filters and fail-on-project-repos; reject JitPack/unreviewed repositories. Pin exact wrapper distribution + official checksum, toolchain vendor/patch, plugins, BOM, dependency locking and checksum verification for resolved artifacts; inspect dependency graph and SBOM before freeze, record licenses and notices, verify Apache-2.0 candidate families (AndroidX, Kotlin, Coil, OkHttp) at actual artifact version, transitive licenses may differ. Gradle/JDK distribution licensing separate from app dependencies. Fira assets SIL OFL with provenance and license in eventual app resources; no font binary added now. No claim license compliance until resolved graph and notices reviewed. Scan exact coordinates and transitives against OSV/GHSA/NVD, triage applicability/severity and remediations, document accepted risk; no claim of zero CVEs. No forced downgrade, ignore validation or disabling TLS. No credentials in public repo. 
## Sources checked 2026-12-05
- https://kotlinlang.org/docs/gradle-configure-project.html (compatibility table), https://kotlinlang.org/docs/ksp-quickstart.html , https://kotlinlang.org/docs/compose-compiler-migration-guide.html
- https://developer.android.com/build/releases/agp-9-4-0-release-notes , https://developer.android.com/build/releases/agp-9-5-0-release-notes , https://developer.android.com/build/migrate-to-built-in-kotlin
- https://developer.android.com/jetpack/androidx/versions/stable-channel , https://developer.android.com/jetpack/androidx/versions , https://developer.android.com/develop/ui/compose/bom
- https://developer.android.com/jetpack/androidx/releases/room , /work, /media3, /navigation, /lifecycle, /paging, /datastore, /biometric, /exifinterface (same release directory)
- https://coil-kt.github.io/coil/changelog/ ; https://github.com/Kotlin/kotlinx.coroutines/releases ; https://github.com/Kotlin/kotlinx.serialization/releases ; https://github.com/square/okhttp/blob/master/README.md
## Exit criteria
Documentary register prepared; exact full dependency lock, AGP/KGP/KSP resolution, AAR metadata, licenses/SBOM, CVE applicability and compilation are OPEN. Build/resolve exercise with new project files only after explicit authorization. Review 06.2 can proceed in documentation while this gate remains open; no production freeze or PHASE07 authorization.
