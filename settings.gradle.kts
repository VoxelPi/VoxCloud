pluginManagement {
    repositories {
        mavenCentral()
        gradlePluginPortal()
    }
    includeBuild("build-logic")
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

enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")
