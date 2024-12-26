plugins {
    id("voxcloud.build")
    id("voxcloud.publish")
}

repositories {
    maven { url = uri("https://repo.papermc.io/repository/maven-public/") }
}

dependencies {
    api(projects.voxcloudPlatform.voxcloudPlatformServerApi)

    // Paper
    compileOnly(libs.paper.api)

    // Libraries
    compileOnlyApi(libs.mclib.server.paper.api)
}
