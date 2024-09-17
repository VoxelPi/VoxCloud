import io.papermc.paperweight.userdev.ReobfArtifactConfiguration

plugins {
    id("voxcloud.build")
    alias(libs.plugins.shadow)
    alias(libs.plugins.paperweight.userdev)
    alias(libs.plugins.blossom)
}

dependencies {
    api(projects.voxcloudPlatform.voxcloudPlatformServerPaperApi)
    implementation(projects.voxcloudPlatform.voxcloudPlatformServerCommon)

    // Paper
    paperweight.paperDevBundle("1.21.1-R0.1-SNAPSHOT")
}

paperweight.reobfArtifactConfiguration = ReobfArtifactConfiguration.MOJANG_PRODUCTION

tasks {
    assemble {
        dependsOn(shadowJar)
    }

    shadowJar {
        doLast {
            project.copy {
                from(outputs.files.singleFile)
                into(rootProject.layout.buildDirectory.dir("libs"))

                rename { "voxcloud-platform-paper-${version}.jar" }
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
