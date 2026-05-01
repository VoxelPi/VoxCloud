plugins {
    id("voxcloud.build")
    id("voxcloud.publish")
    alias(libs.plugins.fabric.loom)
}

base {
    archivesName.set("voxcloud-fabric-api")
}

dependencies {
    // Project
    api(projects.voxcloudTether.voxcloudServerApi)

    // Fabric
    minecraft(libs.minecraft)
    compileOnly(libs.fabric.loader)
    compileOnly(libs.fabric.api)
    compileOnly(libs.fabric.language.kotlin)
    compileOnly(libs.fabric.permission.api)

    // Libraries
    compileOnly(libs.kotlin.stdlib)
    compileOnlyApi(libs.mclib.server.fabric.api)
    compileOnlyApi(libs.adventure.platform.fabric)
}
