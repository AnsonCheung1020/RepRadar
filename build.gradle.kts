buildscript {
    repositories {
        google()
        mavenCentral()
    }
}

plugins {
    // Version catalogs for plugin references (defined in gradle/libs.versions.toml)
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.jetbrains.kotlin.android) apply false

    id("com.google.gms.google-services") version "4.4.2" apply false
}

// If you have other modules, you would apply them here similarly.
