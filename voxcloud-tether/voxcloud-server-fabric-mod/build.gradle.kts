plugins {
    id("voxcloud.build")
    alias(libs.plugins.blossom)
    alias(libs.plugins.shadow)
    alias(libs.plugins.fabric.loom)
}

base {
    archivesName.set("voxcloud-fabric")
}

dependencies {
    // Project
    apiAndShadow(project(path = ":voxcloud-tether:voxcloud-server-fabric-api", configuration = "namedElements"))
    implementationAndShadow(projects.voxcloudTether.voxcloudServerCommon)

    // Fabric
    minecraft(libs.minecraft)
    mappings(variantOf(libs.yarn) { classifier("v2") })
    modImplementation(libs.fabric.loader)
    modImplementation(libs.fabric.api)
    modImplementation(libs.fabric.language.kotlin)
    modImplementation(libs.fabric.permission.api)

    // Libraries
    compileOnly(libs.kotlin.stdlib)
    modImplementation(libs.adventure.platform.fabric)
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

// See https://docs.gradle.org/8.12/userguide/configuration_cache.html#config_cache:requirements:use_project_during_execution
interface Injected {
    @get:Inject val fs: FileSystemOperations
}

tasks {
    remapJar {
        dependsOn(shadowJar)

        inputFile = file(shadowJar.get().archiveFile)

        val injected = project.objects.newInstance<Injected>()

        doLast {
            injected.fs.copy {
                from(outputs.files.singleFile)
                into(rootProject.layout.buildDirectory.dir("libs"))

                rename { "voxcloud-tether-fabric-${version}.jar" }
            }
        }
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
