plugins {
    id("voxcloud.build")
    alias(libs.plugins.shadow)
    alias(libs.plugins.blossom)
    alias(libs.plugins.fabric.loom)
}

base {
    archivesName.set("voxcloud-fabric")
}

dependencies {
    apiAndShadow(projects.voxcloudTether.voxcloudServerFabricApi)
    implementationAndShadow(projects.voxcloudTether.voxcloudServerCommon)

    // Fabric
    minecraft(libs.minecraft)
    mappings(variantOf(libs.yarn) { classifier("v2") })
    modImplementation(libs.fabric.loader)
    modImplementation(libs.fabric.api)
    modImplementation(libs.fabric.language.kotlin)
    modImplementationAndInclude(libs.fabric.permission.api)

    // Libraries
    implementationAndShadow(libs.mclib.api)
    implementationAndShadow(libs.event)
    implementationAndShadow(libs.voxlib)
    modImplementationAndInclude(libs.adventure.platform.fabric)
    implementationAndShadow(libs.adventure.serializer.configurate4)
    implementationAndShadow(libs.bundles.configurate)

    // Libraries
    implementationAndShadow(libs.hikaricp)
    implementationAndShadow(libs.lettuce.core)
    implementationAndShadow(libs.postgresql)
    implementationAndShadow(libs.rabbitmq.amqp.client)
    implementationAndShadow(libs.kotlinx.coroutines.reactive)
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

fun DependencyHandlerScope.implementationAndShadow(dep: Any) {
    implementation(dep)
    shadow(dep)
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
