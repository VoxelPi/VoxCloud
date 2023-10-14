plugins {
    alias(libs.plugins.blossom)
    alias(libs.plugins.indra.git)
    `java-library`
    `maven-publish`
}

dependencies {
    // Project
    api(project(":voxcloud-network:voxcloud-network-api"))

    testImplementation(platform("org.junit:junit-bom:5.9.1"))
    testImplementation("org.junit.jupiter:junit-jupiter")
}

sourceSets {
    main {
        blossom {
            kotlinSources {
                property("version", project.version.toString())
                property("git_commit", indraGit.commit()?.name ?: "<none>")
                property("git_branch", indraGit.branchName() ?: "<none>")
            }
        }
    }
}

tasks.test {
    useJUnitPlatform()
}
