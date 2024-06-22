plugins {
    id("voxcloud.build")
    id("voxcloud.publish")
}

dependencies {
    compileOnly(kotlin("stdlib"))

    // Project
    api(projects.voxcloudPlatform.voxcloudPlatformApi)
    api(projects.voxcloudNetwork.voxcloudNetworkCommon)
}
