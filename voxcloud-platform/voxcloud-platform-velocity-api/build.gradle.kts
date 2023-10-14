plugins {
    `java-library`
    `maven-publish`
}

repositories {
    maven { url = uri("https://repo.papermc.io/repository/maven-public/") }
}

dependencies {
    api(project(":voxcloud-platform:voxcloud-platform-api"))

    // Velocity
    compileOnly(libs.velocity.api)
}
