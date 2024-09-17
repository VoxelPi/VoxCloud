plugins {
    id("voxcloud.build")
    `java-library`
}

dependencies {
    compileOnly(kotlin("stdlib"))

    // Project
    api(projects.voxcloudPlatform.voxcloudPlatformProxyApi)
    api(projects.voxcloudPlatform.voxcloudPlatformCommon)
}
