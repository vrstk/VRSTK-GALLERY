plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.ksp)
}
android {
    namespace = "ru.vrstk.gallery.core.database"
    compileSdk {
        version = release(libs.versions.compileSdk.get().toInt()) {
            minorApiLevel = libs.versions.compileSdkMinor.get().toInt()
        }
    }
    defaultConfig {
        minSdk = libs.versions.minSdk.get().toInt()
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
dependencies {
    debugImplementation(libs.room.runtime)
    add("kspDebug", libs.room.compiler)

    implementation(project(":core:model"))
    implementation(project(":core:domain"))
}

ksp { arg("room.schemaLocation", layout.buildDirectory.dir("schemas").get().asFile.path) }
