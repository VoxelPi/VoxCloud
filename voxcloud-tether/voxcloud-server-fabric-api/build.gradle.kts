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
    mappings(variantOf(libs.yarn) { classifier("v2") })
    modCompileOnly(libs.fabric.loader)
    modCompileOnly(libs.fabric.api)
    modCompileOnly(libs.fabric.language.kotlin)
    modCompileOnly(libs.fabric.permission.api)

    // Libraries
    compileOnly(libs.kotlin.stdlib)
    modCompileOnlyApi(libs.mclib.server.fabric.api)
    modCompileOnlyApi(libs.adventure.platform.fabric)
}
