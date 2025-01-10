pluginManagement {
    repositories {
        maven("https://maven.fabricmc.net/") { name = "Fabric" }
        mavenCentral()
        gradlePluginPortal()
    }
    includeBuild("build-logic")
}

rootProject.name = "voxcloud"
include("voxcloud-cloud:voxcloud-cloud-api")
include("voxcloud-cloud:voxcloud-cloud-common")
include("voxcloud-controller:voxcloud-controller-api")
include("voxcloud-controller:voxcloud-controller-application")
include("voxcloud-tether:voxcloud-proxy-api")
include("voxcloud-tether:voxcloud-proxy-common")
include("voxcloud-tether:voxcloud-proxy-velocity-api")
include("voxcloud-tether:voxcloud-proxy-velocity-plugin")
include("voxcloud-tether:voxcloud-server-api")
include("voxcloud-tether:voxcloud-server-common")
include("voxcloud-tether:voxcloud-server-fabric-api")
include("voxcloud-tether:voxcloud-server-fabric-mod")
include("voxcloud-tether:voxcloud-server-paper-api")
include("voxcloud-tether:voxcloud-server-paper-plugin")
include("voxcloud-tether:voxcloud-tether-api")
include("voxcloud-tether:voxcloud-tether-common")

enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")
