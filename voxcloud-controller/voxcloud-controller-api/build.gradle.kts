plugins {
    id("voxcloud.build")
    id("voxcloud.publish")
}

dependencies {
    api(projects.voxcloudCloud.voxcloudCloudApi)
}
