plugins {
    id("voxcloud.build")
    id("voxcloud.publish")
}

dependencies {
    compileOnlyApi(libs.kotlin.stdlib)
    compileOnlyApi(libs.kotlin.reflect)
    compileOnlyApi(libs.bundles.kotlinx.coroutines)

    // Libraries
    compileOnlyApi(libs.event)
    compileOnlyApi(libs.bundles.adventure)
    compileOnlyApi(libs.mclib.api)
    compileOnlyApi(libs.gson)
    compileOnlyApi(libs.lettuce.core)
    compileOnlyApi(libs.bundles.ktor.client)

    // Tests
    testImplementation(libs.bundles.adventure)
}
