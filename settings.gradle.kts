pluginManagement {
    repositories {
        mavenCentral()
        gradlePluginPortal()
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "0.5.0"
}

rootProject.name = "voxcloud"
include("voxcloud-cloud")
include("voxcloud-network-api")
include("voxcloud-wrapper")
