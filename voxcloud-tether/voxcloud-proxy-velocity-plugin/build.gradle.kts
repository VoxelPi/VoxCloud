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
    api(projects.voxcloudTether.voxcloudProxyVelocityApi)
    implementation(projects.voxcloudTether.voxcloudProxyCommon)

    // Velocity
    compileOnly(libs.velocity.api)
    kapt(libs.velocity.api)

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
            exclude(dependency("org.reactivestreams:reactive-streams:.*"))
        }

        relocate("io.netty", "net.voxelpi.voxcloud.lib.netty")

        val injected = project.objects.newInstance<Injected>()

        doLast {
            injected.fs.copy {
                from(outputs.files.singleFile)
                into(rootProject.layout.buildDirectory.dir("libs"))

                rename { "voxcloud-tether-velocity-${version}.jar" }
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
