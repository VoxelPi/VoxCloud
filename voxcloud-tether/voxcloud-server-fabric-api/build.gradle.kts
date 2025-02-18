plugins {
    id("voxcloud.build")
    id("voxcloud.publish")
    alias(libs.plugins.fabric.loom)
}

base {
    archivesName.set("voxcloud-fabric-api")
}

repositories {
    maven { url = uri("https://repo.papermc.io/repository/maven-public/") }
}

dependencies {
    api(projects.voxcloudTether.voxcloudServerApi)

    // Fabric
    minecraft(libs.minecraft)
    mappings(variantOf(libs.yarn) { classifier("v2") })
    modImplementation(libs.fabric.loader)
    modImplementation(libs.fabric.api)
    modImplementation(libs.fabric.language.kotlin)
    modImplementation(libs.fabric.permission.api)

    // Libraries
}
