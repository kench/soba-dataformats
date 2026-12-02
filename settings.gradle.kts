// soba-dataformats: the Java library for data SOBA uses in its operations. Java 25, built
// with Gradle.
rootProject.name = "soba-dataformats"

pluginManagement {
    repositories {
        gradlePluginPortal()
        mavenCentral()
    }
}

plugins {
    // Downloads the Java 25 toolchain when the machine doesn't have one.
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

dependencyResolutionManagement {
    repositoriesMode = RepositoriesMode.FAIL_ON_PROJECT_REPOS
    repositories {
        mavenCentral()
    }
}

// The library: models, parsers, JDBI and DynamoDB stores, and the Dagger module.
include("lib")
