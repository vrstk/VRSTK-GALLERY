plugins {
    alias(libs.plugins.android.application)
}
android {
    namespace = "ru.vrstk.gallery"
    compileSdk {
        version = release(libs.versions.compileSdk.get().toInt()) {
            minorApiLevel = libs.versions.compileSdkMinor.get().toInt()
        }
    }
    defaultConfig {
        minSdk = libs.versions.minSdk.get().toInt()
        applicationId = "ru.vrstk.gallery"
        targetSdk = libs.versions.targetSdk.get().toInt()
        // Placeholder internal version only; no release version assigned.
        versionCode = 1
        versionName = "0.1.0-foundation"
    }
    buildTypes {
        debug {
            applicationIdSuffix = ".dev"
            versionNameSuffix = "-dev"
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
// Built-in Kotlin (AGP 9+). External dependencies remain dormant pending resolution.
dependencies {
    implementation(project(":core:model"))
    implementation(project(":core:domain"))
    implementation(project(":core:database"))
    implementation(project(":core:storage"))
    implementation(project(":core:security"))
    implementation(project(":core:runtime"))
    implementation(project(":core:media"))
    implementation(project(":core:designsystem"))
    implementation(project(":feature:ui"))
}
