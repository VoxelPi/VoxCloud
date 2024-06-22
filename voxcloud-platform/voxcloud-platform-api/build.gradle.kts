plugins {
    id("voxcloud.build")
    id("voxcloud.publish")
}

dependencies {
    api(projects.voxcloudNetwork.voxcloudNetworkApi)
}
