# LG02 standalone native diagnostic

This is **not the gallery update**. It uses application ID `ru.vrstk.gallery.dev.test`,
a separate app-private data directory, synthetic fixtures and no SAF access.
The activity and helper must stay outside the normal application source sets.

## Build in a disposable copy
Use the verified JDK 17 / Gradle 9.9.4 / Android SDK 37.1 toolchain and
the committed strict dependency locks and verification metadata. From a
clean checkout, archive only tracked source to a disposable directory.
In that copy only:
1. Copy `RoomDiagnosticsActivity.kt` and `../RoomPersistenceSmoke.kt` into
   `app/src/debug/kotlin/ru/vrstk/gallery/`.
2. In `app/build.gradle.kts`, replace debug suffix .dev with .dev.test,
   set versionCode 1 and versionName 0.2.0-room-diagnostics.
3. In the debug manifest, replace launcher activity PreviewActivity with
   RoomDiagnosticsActivity and label VRSTK Gallery with VRSTK Diagnostics.
   Preserve allowBackup=false and all permissions.
4. Assemble debug with `--offline --dependency-verification=strict :app:assembleDebug`,
   using a separate debug signing home. Verify package ID and APK signature.
   Do not merge these three temporary build-source modifications back into
   the gallery app.

## Device procedure
Install alongside the production/developer preview gallery. Launch
VRSTK Diagnostics, run stage 1, tap the explicit process termination button,
relaunch the diagnostic app, run stage 2, and screenshot PASS or failure.
The total expected is 29 assertions: 17 original Room/journal assertions,
4 additional real transaction/reopen assertions, and 8 after restart /
synthetic grant denial assertions. It never requests storage or cloud access.
If interrupted or failed, clear data only for the separate diagnostic package
before retrying. Do not clear the gallery application's data.

Actual SAF revoke, worker fencing, migration and gallery integration are
separate acceptance gates. A built diagnostic APK is not a runtime test pass.
