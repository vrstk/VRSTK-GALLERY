# Developer Preview toolchain

Gradle 9.9.4, JDK 17, AGP 9.4.1, Kotlin and Compose compiler 2.5.0, KSP 2.3.12, Room 2.8.4 and Android SDK 37.1. Gradle 9.9.4 is scoped to the isolated Developer Preview following successful repeated native diagnostics. JetBrains lists full Kotlin 2.5.0 compatibility through Gradle 9.8.1. The technical scope for a production release requires its own admission.

From an environment with JDK 17, Android SDK 37.1 and Build Tools 36.0.0, run:

```sh
./gradlew --dependency-verification=strict :app:assembleDebug
```

The preview uses the debug variant, Android's debug signing key and package ID `ru.vrstk.gallery.dev`. Versioned Gradle locks cover the active dependency scopes. Verification uses pinned SHA-256 for dependencies and metadata. The baseline pins and the separately archived diagnostic probe remain available under `tools/foundation/locks`. Use the app's committed preview locks when building the preview. The build obtains SDK and signing paths from the local environment.
