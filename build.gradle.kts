plugins {
    alias(libs.plugins.kotlin) apply false
    alias(libs.plugins.kapt) apply false
    alias(libs.plugins.dokka)
    alias(libs.plugins.paperweight.userdev) apply false
}

allprojects {
    group = "net.voxelpi.voxcloud"
    version = "0.1.0-SNAPSHOT"

    repositories {
        mavenCentral()
        maven { url = uri("https://oss.sonatype.org/content/repositories/snapshots") }
        maven { url = uri("https://repo.voxelpi.net/repository/maven-public/") }
        mavenLocal()
    }
}

dependencies {
    dokka(projects.voxcloud.voxcloudCloud)
    dokka(projects.voxcloud.voxcloudNetwork.voxcloudNetworkApi)
    dokka(projects.voxcloud.voxcloudPlatform.voxcloudPlatformApi)
    dokka(projects.voxcloud.voxcloudPlatform.voxcloudPlatformProxyApi)
    dokka(projects.voxcloud.voxcloudPlatform.voxcloudPlatformProxyVelocityApi)
    dokka(projects.voxcloud.voxcloudPlatform.voxcloudPlatformServerApi)
    dokka(projects.voxcloud.voxcloudPlatform.voxcloudPlatformServerPaperApi)
}

dokka {
    basePublicationsDirectory.set(layout.buildDirectory.dir("docs"))
}
