import io.papermc.paperweight.userdev.ReobfArtifactConfiguration

plugins {
    id("voxcloud.build")
    alias(libs.plugins.shadow)
    alias(libs.plugins.paperweight.userdev)
    alias(libs.plugins.blossom)
    alias(libs.plugins.run.paper)
}

val tetherEmbed = configurations.create("tetherEmbed") {
    isCanBeConsumed = true
    isCanBeResolved = false

    attributes {
        attribute(Usage.USAGE_ATTRIBUTE, objects.named(Usage.JAVA_RUNTIME))
        attribute(Category.CATEGORY_ATTRIBUTE, objects.named(Category.LIBRARY))
        attribute(Bundling.BUNDLING_ATTRIBUTE, objects.named(Bundling.EXTERNAL))
        attribute(LibraryElements.LIBRARY_ELEMENTS_ATTRIBUTE, objects.named(LibraryElements.JAR))
    }

    // Publish shadowJar as the outgoing artifact for this configuration
    outgoing.artifact(tasks.named("shadowJar"))
}

dependencies {
    compileOnly(libs.kotlin.stdlib)

    api(projects.voxcloudTether.voxcloudServerPaperApi)
    implementation(projects.voxcloudTether.voxcloudServerCommon)

    // Paper
    paperweight.paperDevBundle("26.1.2.build.+")

    // Libraries
    implementation(libs.kotlin.logging.jvm) {
        exclude(group = "org.jetbrains.kotlin")
        exclude(group = "org.jetbrains.kotlinx")
        exclude(group = "org.slf4j")
    }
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

tasks {
    assemble {
        dependsOn(shadowJar)
    }

    shadowJar {
        duplicatesStrategy = DuplicatesStrategy.EXCLUDE
        filesMatching("META-INF/*.kotlin_module") {
            duplicatesStrategy = DuplicatesStrategy.INCLUDE
        }
        dependencies {
            exclude(dependency("org.slf4j:slf4j-api:.*"))
            exclude(dependency("net.kyori:adventure-api:.*"))
            exclude(dependency("net.kyori:adventure-key:.*"))
            exclude(dependency("net.kyori:examination-api:.*"))
            exclude(dependency("net.kyori:examination-string:.*"))
            exclude(dependency("com.google.code.gson:gson:.*"))
            exclude(dependency("org.reactivestreams:reactive-streams:.*"))
            exclude(dependency("org.checkerframework:checker-qual:.*"))
        }
    }

    runServer {
        minecraftVersion("26.1.2")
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
