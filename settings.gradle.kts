pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}
rootProject.name = "VRSTK-GALLERY"
include(":app")
include(":core:model")
include(":core:domain")
include(":core:database")
include(":core:storage")
include(":core:security")
include(":core:runtime")
include(":core:media")
include(":core:designsystem")
include(":feature:ui")

// Apply reviewed security pins before project plugin and dependency resolution.
apply(from = "gradle/security-policy.gradle")
