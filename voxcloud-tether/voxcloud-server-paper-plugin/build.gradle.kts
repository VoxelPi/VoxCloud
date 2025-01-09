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
    api(projects.voxcloudTether.voxcloudServerPaperApi)
    implementation(projects.voxcloudTether.voxcloudServerCommon)

    // Paper
    paperweight.paperDevBundle("1.21.4-R0.1-SNAPSHOT")

    // Libraries
    implementation(libs.hikaricp)
    implementation(libs.lettuce.core)
    implementation(libs.postgresql)
    implementation(libs.rabbitmq.amqp.client)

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
