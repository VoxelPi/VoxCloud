plugins {
    id("voxcloud.build")
    `java-library`
}

dependencies {
    compileOnly(kotlin("stdlib"))

    // Project
    api(projects.voxcloudTether.voxcloudTetherApi)
    api(projects.voxcloudCloud.voxcloudCloudCommon)
}
