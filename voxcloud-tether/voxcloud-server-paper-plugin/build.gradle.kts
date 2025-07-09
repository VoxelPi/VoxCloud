import io.papermc.paperweight.userdev.ReobfArtifactConfiguration

plugins {
    id("voxcloud.build")
    alias(libs.plugins.shadow)
    alias(libs.plugins.paperweight.userdev)
    alias(libs.plugins.blossom)
}

repositories {
    maven(url = "https://repo.dmulloy2.net/nexus/repository/public/")
}

dependencies {
    compileOnly(libs.kotlin.stdlib)

    api(projects.voxcloudTether.voxcloudServerPaperApi)
    implementation(projects.voxcloudTether.voxcloudServerCommon)

    // Paper
    paperweight.paperDevBundle("1.21.7-R0.1-SNAPSHOT")

    // Libraries
    implementation(libs.hikaricp)
    implementation(libs.lettuce.core)
    implementation(libs.postgresql)
    implementation(libs.rabbitmq.amqp.client)
    implementation(libs.bundles.ktor.client) {
        exclude(group = "org.jetbrains.kotlin", module = "kotlin-stdlib")
        exclude(group = "org.jetbrains.kotlinx", module = "kotlinx-coroutines-core")
        exclude(group = "org.slf4j")
    }

    // Plugins
    compileOnly(libs.protocollib)
}

paperweight.reobfArtifactConfiguration = ReobfArtifactConfiguration.MOJANG_PRODUCTION

// See https://docs.gradle.org/8.12/userguide/configuration_cache.html#config_cache:requirements:use_project_during_execution
interface Injected {
    @get:Inject val fs: FileSystemOperations
}

tasks {
    assemble {
        dependsOn(shadowJar)
    }

    shadowJar {
        val injected = project.objects.newInstance<Injected>()
        dependencies {
            exclude(dependency("org.slf4j:slf4j-api:.*"))
            exclude(dependency("net.kyori:adventure-api:.*"))
            exclude(dependency("net.kyori:adventure-key:.*"))
            exclude(dependency("net.kyori:examination-api:.*"))
            exclude(dependency("net.kyori:examination-string:.*"))
            exclude(dependency("com.google.code.gson:gson:.*"))
            exclude(dependency("org.reactivestreams:reactive-streams:.*"))
        }

        doLast {
            injected.fs.copy {
                from(outputs.files.singleFile)
                into(rootProject.layout.buildDirectory.dir("libs"))

                rename { "voxcloud-tether-paper-${version}.jar" }
            }
        }
    }
}

sourceSets {
    main {
        blossom {
            resources {
                property("version", project.version.toString())
            }
        }
    }
}
