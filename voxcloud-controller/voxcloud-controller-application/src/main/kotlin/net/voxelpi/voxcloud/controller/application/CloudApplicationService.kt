package net.voxelpi.voxcloud.controller.application

import com.google.gson.FieldNamingPolicy
import com.google.gson.GsonBuilder
import com.google.gson.JsonParser
import com.google.gson.stream.JsonReader
import net.voxelpi.voxcloud.controller.CloudControllerImpl
import net.voxelpi.voxcloud.controller.util.PaperMCDownloadsAPI
import java.nio.file.Path
import kotlin.io.path.bufferedReader
import kotlin.io.path.createDirectories
import kotlin.io.path.notExists

class CloudApplicationService(
    private val cloud: CloudControllerImpl,
) {

    init {
        for (project in supportedProjects()) {
            projectDirectory(project).createDirectories()
        }
    }

    fun supportedProjects(): Collection<String> {
        return SUPPORTED_PROJECTS
    }

    suspend fun supportedVersions(project: String): List<String> {
        return PaperMCDownloadsAPI.projectInformation(project).versions
    }

    fun currentBuild(project: String, version: String): Int? {
        val projectVersionDirectory = projectVersionDirectory(project, version)
        if (projectVersionDirectory.notExists()) {
            return null
        }

        val gson = GsonBuilder().apply {
            setPrettyPrinting()
            setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES)
        }.create()

        val buildInfo = gson.fromJson(
            JsonParser.parseReader(JsonReader(projectVersionDirectory.resolve("build.json").bufferedReader())),
            PaperMCDownloadsAPI.ProjectVersionBuildInformation::class.java
        )

        return buildInfo.build
    }

    suspend fun installProjectVersion(project: String, version: String, experimental: Boolean = false) {
        PaperMCDownloadsAPI.installLatestVersion(
            project,
            version,
            if (experimental) setOf(PaperMCDownloadsAPI.Channels.STABLE, PaperMCDownloadsAPI.Channels.EXPERIMENTAL) else setOf(PaperMCDownloadsAPI.Channels.STABLE),
            "application",
            projectVersionDirectory(project, version),
        )
    }

    private fun projectDirectory(project: String): Path {
        require(project in SUPPORTED_PROJECTS) { "Project must not be empty" }
        return cloud.workspaceService.applicationDirectory.resolve(project)
    }

    private fun projectVersionDirectory(project: String, version: String): Path {
        require(project in SUPPORTED_PROJECTS) { "Project must not be empty" }
        return projectDirectory(project).resolve(version)
    }

    companion object {
        private val SUPPORTED_PROJECTS = listOf("paper", "velocity")
    }
}
