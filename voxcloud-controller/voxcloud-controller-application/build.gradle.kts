import com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar
import com.github.jengelman.gradle.plugins.shadow.transformers.Log4j2PluginsCacheFileTransformer

plugins {
    id("voxcloud.build")
    alias(libs.plugins.shadow)
    application
}

val embeddedTethers = configurations.create("embeddedTethers") {
    isCanBeResolved = false
    isCanBeResolved = true
}

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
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
    implementation(libs.clikt)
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
    implementation(libs.log4j.slf4j2.impl)
    implementation(libs.kotlin.logging.jvm)
    implementation(libs.bundles.ktor.client) {
        exclude(group = "org.slf4j")
    }
    implementation(libs.ktor.serialization.gson) {
        exclude(group = "org.slf4j")
    }
    implementation(libs.apache.commons.io)
    implementation(libs.rabbitmq.amqp.client)
    implementation(libs.semver)
    implementation(libs.mclib.api)

    // Terminal
    implementation(platform(libs.pearl.bom))
    implementation(libs.pearl.console.log4j)
    runtimeOnly(libs.jline.terminal.ffm)

    // Commands
    implementation(libs.bundles.cloud)

    embeddedTethers(project(path = projects.voxcloudTether.voxcloudServerPaperPlugin.path, configuration = "tetherEmbed"))
    embeddedTethers(project(path = projects.voxcloudTether.voxcloudServerFabricMod.path, configuration = "tetherEmbed"))
    embeddedTethers(project(path = projects.voxcloudTether.voxcloudProxyVelocityPlugin.path, configuration = "tetherEmbed"))
}

application {
    mainClass.set("net.voxelpi.voxcloud.controller.MainKt")
}

val tetherArtifacts = embeddedTethers.incoming.artifactView {
    componentFilter { it is ProjectComponentIdentifier }
}.artifacts

val tetherFiles = tetherArtifacts.artifactFiles

tasks.processResources {
    dependsOn(tetherFiles.buildDependencies)
    from(tetherFiles) {
        into("tethers")
        rename { original ->
            when {
                original.contains("paper", ignoreCase = true) -> "voxcloud-tether-paper.jar"
                original.contains("fabric", ignoreCase = true) -> "voxcloud-tether-fabric.jar"
                original.contains("velocity", ignoreCase = true) -> "voxcloud-tether-velocity.jar"
                else -> original
            }
        }
    }
}

tasks {
    named<ShadowJar>("shadowJar") {
        archiveBaseName = "voxcloud-controller"
        archiveClassifier = ""

        duplicatesStrategy = DuplicatesStrategy.INCLUDE
        mergeServiceFiles()
        transform(Log4j2PluginsCacheFileTransformer::class.java)

        // Merge Netty module version information.
        append("META-INF/io.netty.versions.properties")

        // Preserve dependency licenses and notices.
        append("META-INF/LICENSE")
        append("META-INF/LICENSE.txt")
        append("META-INF/NOTICE")
        append("META-INF/DEPENDENCIES")

        // OSGi metadata is unnecessary for a standalone application.
        exclude("META-INF/versions/11/OSGI-INF/MANIFEST.MF")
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
