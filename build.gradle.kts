plugins {
    alias(libs.plugins.kotlin) apply false
    alias(libs.plugins.kapt) apply false
    alias(libs.plugins.dokka)
    alias(libs.plugins.paperweight.userdev) apply false
    alias(libs.plugins.fabric.loom) apply false
}

allprojects {
    group = "net.voxelpi.voxcloud"
    version = "0.4.2-SNAPSHOT"

    repositories {
        mavenCentral()
        maven("https://central.sonatype.com/repository/maven-snapshots/") {
            name = "sonatype-snapshots"
            mavenContent {
                snapshotsOnly()
            }
        }
        maven { url = uri("https://repo.spongepowered.org/maven/") }
        maven { url = uri("https://repo.voxelpi.net/repository/maven-public/") }
        mavenLocal()
    }
}

dependencies {
    dokka(projects.voxcloud.voxcloudCloud.voxcloudCloudApi)
    dokka(projects.voxcloud.voxcloudController.voxcloudControllerApi)
    dokka(projects.voxcloud.voxcloudTether.voxcloudTetherApi)
    dokka(projects.voxcloud.voxcloudTether.voxcloudProxyApi)
    dokka(projects.voxcloud.voxcloudTether.voxcloudProxyVelocityApi)
    dokka(projects.voxcloud.voxcloudTether.voxcloudServerApi)
    dokka(projects.voxcloud.voxcloudTether.voxcloudServerPaperApi)
}

dokka {
    basePublicationsDirectory.set(layout.buildDirectory.dir("docs"))
}
