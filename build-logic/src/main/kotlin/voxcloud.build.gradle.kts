import org.gradle.accessors.dm.LibrariesForLibs
import org.jetbrains.kotlin.gradle.dsl.KotlinJvmProjectExtension

val libs = the<LibrariesForLibs>()
val javaVersion = JavaVersion.VERSION_25

plugins {
    id("org.jetbrains.kotlin.jvm")
    id("org.jetbrains.dokka")
    id("org.jmailen.kotlinter")
}

repositories {
    mavenCentral()
    maven("https://central.sonatype.com/repository/maven-snapshots/") {
        name = "sonatype-snapshots"
        mavenContent {
            snapshotsOnly()
        }
    }
    maven { url = uri("https://repo.spongepowered.org/maven/") }
    maven { url = uri("https://repo.voxelpi.net/repository/maven-public/") }
    mavenLocal()
}

dependencies {
    compileOnly(libs.kotlin.stdlib)
    compileOnly(libs.kotlin.reflect)

    // Tests
    testImplementation(kotlin("stdlib"))
    testImplementation(libs.kotlin.reflect)
    testImplementation(kotlin("test"))
    testImplementation(platform(libs.junit.bom))
    testImplementation(libs.junit.jupiter)

    testImplementation(libs.slf4j.api)
    testImplementation(libs.log4j.slf4j2.impl)
}

plugins.withId("org.jetbrains.kotlin.jvm") {
    extensions.configure<KotlinJvmProjectExtension>("kotlin") {
        jvmToolchain(25)
        compilerOptions {
            optIn.add("io.lettuce.core.ExperimentalLettuceCoroutinesApi")
            freeCompilerArgs.add("-Xcompanion-blocks-and-extensions")
        }
    }
}

tasks {
    dokka {
        basePublicationsDirectory.set(layout.buildDirectory.dir("docs"))
    }

    test {
        useJUnitPlatform()
    }
}

kotlinter {
    ktlintVersion = "2.0.0"
    reporters = arrayOf("checkstyle", "plain")
}
