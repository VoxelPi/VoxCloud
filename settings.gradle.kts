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
include("voxcloud-platform:voxcloud-platform-server-api")
include("voxcloud-platform:voxcloud-platform-server-common")
include("voxcloud-platform:voxcloud-platform-server-paper-api")
include("voxcloud-platform:voxcloud-platform-server-paper-plugin")
include("voxcloud-platform:voxcloud-platform-proxy-api")
include("voxcloud-platform:voxcloud-platform-proxy-common")
include("voxcloud-platform:voxcloud-platform-proxy-velocity-api")
include("voxcloud-platform:voxcloud-platform-proxy-velocity-plugin")

enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")
