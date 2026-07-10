plugins {
    id("voxcloud.build")
    alias(libs.plugins.blossom)
    alias(libs.plugins.shadow)
    alias(libs.plugins.fabric.loom)
}

// base {
//     archivesName.set("voxcloud-server-fabric-plugin")
// }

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
    // Project
    apiAndShadow(projects.voxcloudTether.voxcloudServerFabricApi)
    implementationAndShadow(projects.voxcloudTether.voxcloudServerCommon)

    // Fabric
    minecraft(libs.minecraft)
    implementation(libs.fabric.loader)
    implementation(libs.fabric.api)
    implementation(libs.fabric.language.kotlin)
    implementation(libs.fabric.permission.api)

    // Libraries
    compileOnly(libs.kotlin.stdlib)
    implementation(libs.adventure.platform.fabric)
    implementationAndShadow(libs.kotlin.logging.jvm) {
        exclude(group = "org.jetbrains.kotlin")
        exclude(group = "org.jetbrains.kotlinx")
        exclude(group = "org.slf4j")
    }
    implementationAndShadow(libs.hikaricp)
    implementationAndShadow(libs.lettuce.core) {
        exclude(group = "io.netty", module = "netty-common")
        exclude(group = "io.netty", module = "netty-handler")
        exclude(group = "io.netty", module = "netty-transport")
    }
    implementationAndShadow(libs.postgresql)
    implementationAndShadow(libs.rabbitmq.amqp.client)
    implementationAndShadow(libs.kotlinx.coroutines.reactive) {
        exclude(group = "org.jetbrains.kotlin", module = "kotlin-stdlib")
        exclude(group = "org.jetbrains.kotlinx", module = "kotlinx-coroutines-core")
    }
    implementationAndShadow(libs.bundles.ktor.client) {
        exclude(group = "org.jetbrains.kotlin", module = "kotlin-stdlib")
        exclude(group = "org.jetbrains.kotlinx", module = "kotlinx-coroutines-core")
        exclude(group = "org.slf4j")
    }
}

fun DependencyHandlerScope.implementationAndInclude(dep: Any) {
    implementation(dep)
    include(dep)
}

fun DependencyHandlerScope.apiAndShadow(dep: Any) {
    api(dep)
    shadow(dep)
}

fun DependencyHandlerScope.implementationAndShadow(dependency: Dependency) {
    implementation(dependency)
    shadow(dependency)
}

object NoAction : Action<ExternalModuleDependency> {
    override fun execute(t: ExternalModuleDependency) {}
}

fun DependencyHandlerScope.implementationAndShadow(dependency: Provider<*>, dependencyConfiguration: Action<ExternalModuleDependency> = NoAction) {
    implementation(dependency, dependencyConfiguration)
    shadow(dependency, dependencyConfiguration)
}

loom {
    runs {
        named("server") {
            generateRunConfig = true
            runDirectory = file("run")
        }
    }
}

tasks {
    jar {
        dependsOn(shadowJar)
        mustRunAfter(shadowJar)

        // Set the input jar for the task. Here use the shadow Jar that include the .class of the transitive dependency
        from({
            zipTree(shadowJar.get().archiveFile.get().asFile)
        })

        duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    }

    shadowJar {
        configurations = listOf(project.configurations.shadow.get())
        exclude("META-INF")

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
