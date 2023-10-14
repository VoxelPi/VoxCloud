import com.github.jengelman.gradle.plugins.shadow.transformers.Log4j2PluginsCacheFileTransformer

plugins {
    alias(libs.plugins.blossom)
    alias(libs.plugins.indra.git)
    alias(libs.plugins.shadow)
    application
}

dependencies {
    // Kotlin
    implementation(libs.kotlin.stdlib)
    implementation(libs.kotlin.reflect)
    implementation(libs.bundles.kotlinx.coroutines)

    // Project
    implementation(project(":voxcloud-network:voxcloud-network-api"))

    // Libraries
    implementation(libs.gson)
    implementation(libs.slf4j.api)
    implementation(libs.log4j.slf4j.impl)
    implementation(libs.kotlin.logging.jvm)
    implementation(libs.bundles.ktor.client)

    // Terminal
    implementation(libs.jline.terminal.jna)
    implementation(libs.jline.reader)
    implementation(libs.terminalconsoleappender) {
        exclude("org.apache.logging.log4j", module = "log4j-core")
    }
    implementation("io.ktor:ktor-client-content-negotiation:2.3.5")

    testImplementation(platform("org.junit:junit-bom:5.9.1"))
    testImplementation("org.junit.jupiter:junit-jupiter")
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
                property("git_branch", indraGit.branchName() ?: "<none>")
            }
        }
    }
}

tasks {
    test {
        useJUnitPlatform()
    }

    shadowJar {
        transform(Log4j2PluginsCacheFileTransformer::class.java)
    }

    named<JavaExec>("run") {
        standardInput = System.`in`
    }
}
