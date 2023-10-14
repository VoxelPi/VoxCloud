dependencies {
    compileOnly(kotlin("stdlib"))

    // Project
    api(project(":voxcloud-platform:voxcloud-platform-api"))
    implementation(project(":voxcloud-network:voxcloud-network-common"))
}
