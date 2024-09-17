plugins {
    id("voxcloud.build")
    `java-library`
}

dependencies {
    compileOnly(kotlin("stdlib"))

    // Project
    api(projects.voxcloudPlatform.voxcloudPlatformServerApi)
    api(projects.voxcloudPlatform.voxcloudPlatformCommon)
}
