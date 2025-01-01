plugins {
    id("voxcloud.build")
    `java-library`
}

dependencies {
    compileOnly(kotlin("stdlib"))

    // Project
    api(projects.voxcloudTether.voxcloudServerApi)
    api(projects.voxcloudTether.voxcloudTetherCommon)
}
