plugins {
    id("voxcloud.build")
    alias(libs.plugins.blossom)
    alias(libs.plugins.shadow)
    alias(libs.plugins.fabric.loom)
}

// base {
//     archivesName.set("voxcloud-server-fabric-plugin")
// }

val tetherEmbed by configurations.creating {
    isCanBeConsumed = true
    isCanBeResolved = false

    attributes {
        attribute(Usage.USAGE_ATTRIBUTE, objects.named(Usage.JAVA_RUNTIME))
        attribute(Category.CATEGORY_ATTRIBUTE, objects.named(Category.LIBRARY))
        attribute(Bundling.BUNDLING_ATTRIBUTE, objects.named(Bundling.EXTERNAL))
        attribute(LibraryElements.LIBRARY_ELEMENTS_ATTRIBUTE, objects.named(LibraryElements.JAR))
    }

    // Publish shadowJar as the outgoing artifact for this configuration
    outgoing.artifact(tasks.named("remapJar"))
}

dependencies {
    // Project
    apiAndShadow(project(path = ":voxcloud-tether:voxcloud-server-fabric-api", configuration = "namedElements"))
    implementationAndShadow(projects.voxcloudTether.voxcloudServerCommon)

    // Fabric
    minecraft(libs.minecraft)
    mappings(loom.officialMojangMappings())
    modImplementation(libs.fabric.loader)
    modImplementation(libs.fabric.api)
    modImplementation(libs.fabric.language.kotlin)
    modImplementation(libs.fabric.permission.api)

    // Libraries
    compileOnly(libs.kotlin.stdlib)
    modImplementation(libs.adventure.platform.fabric)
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

fun DependencyHandlerScope.modImplementationAndInclude(dep: Any) {
    modImplementation(dep)
    include(dep)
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
            setIdeConfigGenerated(true)
            setRunDir("run")
        }
    }
}

tasks {
    remapJar {
        dependsOn(shadowJar)
        mustRunAfter(shadowJar)
        inputFile = file(shadowJar.get().archiveFile)
    }

    shadowJar {
        configurations = listOf(project.configurations.shadow.get())
        exclude("META-INF")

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
