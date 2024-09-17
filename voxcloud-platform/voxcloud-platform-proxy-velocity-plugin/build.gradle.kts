plugins {
    id("voxcloud.build")
//    alias(libs.plugins.kapt)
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
//    kapt(libs.velocity.api)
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

        doLast {
            project.copy {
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
