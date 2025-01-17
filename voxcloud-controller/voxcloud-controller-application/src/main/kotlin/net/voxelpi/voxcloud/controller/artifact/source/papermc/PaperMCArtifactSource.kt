package net.voxelpi.voxcloud.controller.artifact.source.papermc

import com.google.gson.FieldNamingPolicy
import com.google.gson.GsonBuilder
import net.voxelpi.voxcloud.controller.api.artifact.Artifact
import net.voxelpi.voxcloud.controller.api.artifact.ArtifactSource
import net.voxelpi.voxcloud.controller.api.artifact.ArtifactVariant
import net.voxelpi.voxcloud.controller.util.PaperMCDownloadsAPI
import java.io.IOException
import java.nio.file.Path
import kotlin.io.path.bufferedReader
import kotlin.io.path.bufferedWriter
import kotlin.io.path.copyTo
import kotlin.io.path.createDirectories
import kotlin.io.path.notExists

class PaperMCArtifactSource(
    dataDirectory: Path,
) : ArtifactSource<PaperMCArtifactConfig>("papermc", PaperMCArtifactConfig::class, dataDirectory) {

    private val gson = GsonBuilder().apply {
        setPrettyPrinting()
        setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES)
    }.create()

    override suspend fun fetch(artifact: Artifact<PaperMCArtifactConfig>) {
        require(artifact.config.project in SUPPORTED_PROJECTS) { "Invalid project ${artifact.id} for papermc artifact source" }

        val projectDirectory = dataDirectory.resolve(artifact.config.project)
        projectDirectory.createDirectories()
        val projectFile = projectDirectory.resolve("project.json")

        val project = PaperMCDownloadsAPI.projectInformation(artifact.config.project)
        projectFile.bufferedWriter().use {
            gson.toJson(project, it)
        }
    }

    override fun availableVersions(artifact: Artifact<PaperMCArtifactConfig>): List<String> {
        return loadProject(artifact.config.project)?.versions ?: emptyList()
    }

    override suspend fun installArtifactVariant(artifact: Artifact<PaperMCArtifactConfig>, version: String, experimental: Boolean): ArtifactVariant<PaperMCArtifactConfig>? {
        val projectDirectory = dataDirectory.resolve(artifact.config.project)
        val versionDirectory = projectDirectory.resolve(version)
        versionDirectory.createDirectories()

        val channels = if (experimental) {
            setOf(PaperMCDownloadsAPI.Channels.DEFAULT, PaperMCDownloadsAPI.Channels.EXPERIMENTAL)
        } else {
            setOf(PaperMCDownloadsAPI.Channels.DEFAULT)
        }

        PaperMCDownloadsAPI.installLatestVersion(artifact.config.project, version, channels, "application", versionDirectory) ?: {
            throw RuntimeException("Failed to install papermc artifact ${artifact.config.project} version $version")
        }
        return ArtifactVariant(artifact, version, "${artifact.config.project}.jar")
    }

    override fun artifactVariant(artifact: Artifact<PaperMCArtifactConfig>, version: String): ArtifactVariant<PaperMCArtifactConfig>? {
        val projectDirectory = dataDirectory.resolve(artifact.config.project)
        val versionDirectory = projectDirectory.resolve(version)
        if (versionDirectory.resolve("build.json").notExists()) {
            return null
        }
        return ArtifactVariant(artifact, version, "${artifact.config.project}.jar")
    }

    override fun copyArtifactVariantTo(artifactVariant: ArtifactVariant<PaperMCArtifactConfig>, destination: Path): Result<Unit> {
        val projectDirectory = dataDirectory.resolve(artifactVariant.artifact.config.project)
        val versionDirectory = projectDirectory.resolve(artifactVariant.version)
        if (versionDirectory.resolve("build.json").notExists()) {
            return Result.failure(Exception("Artifact ${artifactVariant.artifact.id} version $versionDirectory is not installed"))
        }

        try {
            versionDirectory.resolve(artifactVariant.filename).copyTo(destination, overwrite = true)
        } catch (exception: IOException) {
            return Result.failure(exception)
        }
        return Result.success(Unit)
    }

    private fun loadProject(project: String): PaperMCDownloadsAPI.ProjectInformation? {
        require(project in SUPPORTED_PROJECTS) { "Invalid project '$project' for papermc artifact source" }

        val projectDirectory = dataDirectory.resolve(project)
        projectDirectory.createDirectories()
        val projectFile = projectDirectory.resolve("project.json")
        if (projectFile.notExists()) {
            return null
        }

        projectFile.bufferedReader().use {
            return gson.fromJson<PaperMCDownloadsAPI.ProjectInformation>(it, PaperMCDownloadsAPI.ProjectInformation::class.java)
        }
    }

    companion object {

        private val SUPPORTED_PROJECTS = setOf(
            PaperMCDownloadsAPI.Projects.FOLIA,
            PaperMCDownloadsAPI.Projects.PAPER,
            PaperMCDownloadsAPI.Projects.VELOCITY,
        )
    }
}
