import org.jetbrains.dokka.gradle.DokkaPlugin
import org.jetbrains.kotlin.gradle.plugin.KotlinPluginWrapper

plugins {
    alias(libs.plugins.kotlin)
    alias(libs.plugins.kapt) apply false
    alias(libs.plugins.dokka)
    alias(libs.plugins.shadow) apply false
    alias(libs.plugins.indra.git)
    alias(libs.plugins.blossom) apply false
    alias(libs.plugins.paperweight.userdev) apply false
}

allprojects {
    group = "net.voxelpi.voxcloud"
    version = "0.1.0-SNAPSHOT"

    repositories {
        mavenCentral()
        maven { url = uri("https://oss.sonatype.org/content/repositories/snapshots") }
        mavenLocal()
    }
}

subprojects {
    apply<KotlinPluginWrapper>()
    apply<DokkaPlugin>()

    kotlin {
        jvmToolchain(17)
    }

    tasks {
        dokkaHtml.configure {
            outputDirectory.set(layout.buildDirectory.dir("docs"))
        }
    }
}

tasks {
    dokkaHtmlMultiModule {
        outputDirectory.set(layout.buildDirectory.dir("docs"))
    }
}
