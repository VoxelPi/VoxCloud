plugins {
    id("voxcloud.build")
    id("voxcloud.publish")
}

dependencies {
    api(projects.voxcloudTether.voxcloudTetherApi)

    // Libraries
    compileOnlyApi(libs.mclib.server.api)
}
