pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositories {
        // The only link to the KMP project: the Maven repository it builds.
        maven { url = uri("../../dist/android") }
        google()
        mavenCentral()
    }
}

rootProject.name = "shared-core-sample-android"
include(":app")
