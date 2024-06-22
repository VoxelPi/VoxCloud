plugins {
    id("voxcloud.build")
    id("voxcloud.publish")
}

dependencies {
    api(libs.kotlin.stdlib)
    api(libs.kotlin.reflect)
    api(libs.bundles.kotlinx.coroutines)

    // Libraries
//    api(libs.event)
}
