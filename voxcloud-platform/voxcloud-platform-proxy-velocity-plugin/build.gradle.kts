plugins {
    id("voxcloud.build")
    alias(libs.plugins.kapt)
    alias(libs.plugins.shadow)
    alias(libs.plugins.blossom)
}

repositories {
    maven { url = uri("https://repo.papermc.io/repository/maven-public/") }
}

dependencies {
    api(projects.voxcloudPlatform.voxcloudPlatformProxyVelocityApi)
    implementation(projects.voxcloudPlatform.voxcloudPlatformProxyCommon)

    // Velocity
    compileOnly(libs.velocity.api)
    kapt(libs.velocity.api)

    // Libraries
    implementation(libs.kotlin.stdlib)
    implementation(libs.kotlin.reflect)
    implementation(libs.bundles.kotlinx.coroutines)
    implementation(libs.event)
    implementation(libs.rabbitmq.amqp.client)
}

// See https://docs.gradle.org/8.12/userguide/configuration_cache.html#config_cache:requirements:use_project_during_execution
interface Injected {
    @get:Inject val fs: FileSystemOperations
}

tasks {
    shadowJar {

        dependencies {
            exclude(dependency("org.slf4j:slf4j-api:.*"))
            exclude(dependency("net.kyori:adventure-api:.*"))
            exclude(dependency("net.kyori:adventure-key:.*"))
            exclude(dependency("net.kyori:examination-api:.*"))
            exclude(dependency("net.kyori:examination-string:.*"))
            exclude(dependency("com.google.code.gson:gson:.*"))
        }

        relocate("io.netty", "net.voxelpi.voxcloud.lib.netty")

        val injected = project.objects.newInstance<Injected>()

        doLast {
            injected.fs.copy {
                from(outputs.files.singleFile)
                into(rootProject.layout.buildDirectory.dir("libs"))

                rename { "voxcloud-platform-velocity-${version}.jar" }
            }
        }
    }

    assemble {
        dependsOn("shadowJar")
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
