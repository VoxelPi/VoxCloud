plugins {
    alias(libs.plugins.kotlin)
    alias(libs.plugins.blossom)
    alias(libs.plugins.indra.git)
    application
}

dependencies {
    // Kotlin
    implementation(libs.kotlin.stdlib)
    implementation(libs.kotlin.reflect)
    implementation(libs.bundles.kotlinx.coroutines)

    // Libraries
    implementation(libs.kotlin.logging.jvm)

    testImplementation(platform("org.junit:junit-bom:5.9.1"))
    testImplementation("org.junit.jupiter:junit-jupiter")
}

tasks.test {
    useJUnitPlatform()
}

application {
    mainClass.set("net.voxelpi.voxcloud.cloud.MainKt")
}

sourceSets {
    main {
        blossom {
            kotlinSources {
                property("version", project.version.toString())
                property("git_commit", indraGit.commit()?.name ?: "<none>")
            }
        }
    }
}
