plugins {
    id("voxcloud.build")
    `java-library`
    alias(libs.plugins.blossom)
    alias(libs.plugins.indra.git)
}

dependencies {
    // Project
    api(projects.voxcloudCloud.voxcloudCloudApi)

    // Libraries
    compileOnlyApi(libs.bundles.configurate)
    compileOnlyApi(libs.rabbitmq.amqp.client)
    compileOnlyApi(libs.hikaricp)
    compileOnlyApi(libs.lettuce.core)
    compileOnlyApi(libs.bundles.ktor.client)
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
