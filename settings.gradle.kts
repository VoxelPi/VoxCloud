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
include("voxcloud-network:voxcloud-network-api")
include("voxcloud-network:voxcloud-network-common")
include("voxcloud-platform:voxcloud-platform-api")
include("voxcloud-platform:voxcloud-platform-common")
include("voxcloud-platform:voxcloud-platform-paper-api")
include("voxcloud-platform:voxcloud-platform-paper-plugin")
include("voxcloud-platform:voxcloud-platform-velocity-api")
include("voxcloud-platform:voxcloud-platform-velocity-plugin")
