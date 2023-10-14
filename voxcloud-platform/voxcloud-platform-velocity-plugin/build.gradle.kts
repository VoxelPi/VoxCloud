plugins {
//    alias(libs.plugins.kapt)
    alias(libs.plugins.shadow)
    alias(libs.plugins.blossom)
}

repositories {
    maven { url = uri("https://repo.papermc.io/repository/maven-public/") }
}

dependencies {
    api(project(":voxcloud-platform:voxcloud-platform-velocity-api"))
    implementation(project(":voxcloud-platform:voxcloud-platform-common"))

    // Velocity
    compileOnly(libs.velocity.api)
//    kapt(libs.velocity.api)
}

tasks {
    shadowJar {
        archiveBaseName.set("voxcloud-platform-velocity-plugin")
        archiveVersion.set("${project.version}")
        archiveClassifier.set("")

        dependencies {
            exclude(dependency("org.slf4j:slf4j-api:.*"))
            exclude(dependency("net.kyori:adventure-api:.*"))
            exclude(dependency("net.kyori:adventure-key:.*"))
            exclude(dependency("net.kyori:examination-api:.*"))
            exclude(dependency("net.kyori:examination-string:.*"))
            exclude(dependency("com.google.code.gson:gson:.*"))
        }

        relocate("io.netty", "net.voxelpi.voxcloud.lib.netty")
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
