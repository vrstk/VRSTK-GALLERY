plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose.compiler)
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
        versionCode = 4
        versionName = "0.1.3"
    }
    buildTypes {
        debug {
            applicationIdSuffix = ".dev"
            versionNameSuffix = "-preview"
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
dependencies {
    debugImplementation(libs.activity.compose)
    debugImplementation(libs.lifecycle.viewmodel.compose)
    debugImplementation(libs.room.runtime)
    debugImplementation(libs.coroutines.core)

    debugImplementation(platform(libs.compose.bom))
    debugImplementation(libs.compose.ui)
    debugImplementation(libs.material3)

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
