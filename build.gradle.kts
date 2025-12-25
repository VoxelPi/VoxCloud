plugins {
    alias(libs.plugins.kotlin) apply false
    alias(libs.plugins.kapt) apply false
    alias(libs.plugins.dokka)
    alias(libs.plugins.paperweight.userdev) apply false
    alias(libs.plugins.fabric.loom) apply false
}

allprojects {
    group = "net.voxelpi.voxcloud"
    version = "0.2.0-SNAPSHOT"

    repositories {
        mavenCentral()
        maven { url = uri("https://s01.oss.sonatype.org/content/repositories/snapshots/") }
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
