plugins {
    id("voxcloud.build")
    id("voxcloud.publish")
    alias(libs.plugins.blossom)
    alias(libs.plugins.indra.git)
}

dependencies {
    // Project
    api(projects.voxcloudNetwork.voxcloudNetworkApi)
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
