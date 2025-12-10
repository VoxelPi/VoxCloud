import com.github.jengelman.gradle.plugins.shadow.transformers.Log4j2PluginsCacheFileTransformer

plugins {
    id("voxcloud.build")
    alias(libs.plugins.shadow)
    application
}

dependencies {
    // Project
    api(projects.voxcloudController.voxcloudControllerApi)
    implementation(projects.voxcloudCloud.voxcloudCloudCommon)

    // Libraries
    implementation(libs.kotlin.stdlib)
    implementation(libs.kotlin.reflect)
    implementation(libs.bundles.kotlinx.coroutines)
    implementation(libs.kotlinx.io.core) {
        exclude(group = "org.slf4j")
    }
    implementation(libs.bundles.adventure)
    implementation(libs.bundles.configurate)
    implementation(libs.bundles.moonshine)
    implementation(libs.event)
    implementation(libs.gson)
    implementation(libs.guava)
    implementation(libs.hikaricp) {
        exclude(group = "org.slf4j")
    }
    implementation(libs.lettuce.core)
    implementation(libs.postgresql)
    implementation(libs.voxlib)
    implementation(libs.slf4j.api)
    implementation(libs.log4j.core)
    implementation(libs.log4j.slf4j.impl)
    implementation(libs.kotlin.logging.jvm)
    implementation(libs.bundles.ktor.client) {
        exclude(group = "org.slf4j")
    }
    implementation(libs.ktor.serialization.gson) {
        exclude(group = "org.slf4j")
    }
    implementation(libs.apache.commons.cli)
    implementation(libs.apache.commons.io)
    implementation(libs.rabbitmq.amqp.client)
    implementation(libs.mclib.api)

    // Terminal
    implementation(libs.bundles.jline)
    implementation(libs.terminalconsoleappender) {
        exclude("org.apache.logging.log4j", module = "log4j-core")
    }

    // Commands
    implementation(libs.bundles.cloud)
}

application {
    mainClass.set("net.voxelpi.voxcloud.controller.MainKt")
}

tasks {
    shadowJar {
        transform(Log4j2PluginsCacheFileTransformer::class.java)
    }

    named<JavaExec>("run") {
        standardInput = System.`in`
    }

    jar {
        manifest {
            attributes(
                "Main-Class" to "net.voxelpi.voxcloud.controller.MainKt",
                "Multi-Release" to true
            )
        }
    }
}
