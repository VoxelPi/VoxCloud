plugins {
    id("voxcloud.build")
    `java-library`
}

dependencies {
    compileOnly(kotlin("stdlib"))

    // Project
    api(projects.voxcloudTether.voxcloudProxyApi)
    api(projects.voxcloudTether.voxcloudTetherCommon)
}
