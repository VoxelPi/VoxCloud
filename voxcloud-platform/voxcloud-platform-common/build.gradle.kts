plugins {
    id("voxcloud.build")
    `java-library`
}

dependencies {
    compileOnly(kotlin("stdlib"))

    // Project
    api(projects.voxcloudPlatform.voxcloudPlatformApi)
    api(projects.voxcloudNetwork.voxcloudNetworkCommon)
}
