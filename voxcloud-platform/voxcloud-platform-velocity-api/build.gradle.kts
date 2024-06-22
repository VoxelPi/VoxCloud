plugins {
    id("voxcloud.build")
    id("voxcloud.publish")
}

repositories {
    maven { url = uri("https://repo.papermc.io/repository/maven-public/") }
}

dependencies {
    api(projects.voxcloudPlatform.voxcloudPlatformApi)

    // Velocity
    compileOnly(libs.velocity.api)
}
