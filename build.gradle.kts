plugins {
    alias(libs.plugins.kotlin) apply false
    alias(libs.plugins.kapt) apply false
    alias(libs.plugins.dokka)
    alias(libs.plugins.paperweight.userdev) apply false
}

allprojects {
    group = "net.voxelpi.voxcloud"
    version = "0.1.0-SNAPSHOT"

    repositories {
        mavenCentral()
        maven { url = uri("https://oss.sonatype.org/content/repositories/snapshots") }
        maven { url = uri("https://s01.oss.sonatype.org/content/repositories/snapshots/") } // TODO: Temporary, for Adventure Snapshots
        maven { url = uri("https://repo.voxelpi.net/repository/maven-public/") }
        mavenLocal()
    }
}

tasks {
    dokkaHtmlMultiModule {
        outputDirectory.set(layout.buildDirectory.dir("docs"))
    }
}
