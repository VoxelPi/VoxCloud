plugins {
    id("voxcloud.build")
    id("voxcloud.publish")
}

dependencies {
    api(projects.voxcloudPlatform.voxcloudPlatformApi)

    // Libraries
    compileOnlyApi(libs.mclib.proxy.api)
}
