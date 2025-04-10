package net.voxelpi.voxcloud.controller.artifact.source.local

import com.google.gson.FieldNamingPolicy
import com.google.gson.GsonBuilder
import io.github.oshai.kotlinlogging.KotlinLogging
import net.voxelpi.voxcloud.controller.api.artifact.Artifact
import net.voxelpi.voxcloud.controller.api.artifact.ArtifactSource
import net.voxelpi.voxcloud.controller.api.artifact.ArtifactVariant
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import kotlin.io.path.bufferedReader
import kotlin.io.path.bufferedWriter
import kotlin.io.path.createDirectories
import kotlin.io.path.isDirectory
import kotlin.io.path.isRegularFile
import kotlin.io.path.listDirectoryEntries
import kotlin.io.path.name
import kotlin.io.path.notExists

class LocalArtifactSource(
    dataDirectory: Path,
) : ArtifactSource<LocalArtifactConfig>("local", LocalArtifactConfig::class, dataDirectory) {

    private val gson = GsonBuilder().apply {
        setPrettyPrinting()
        setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES)
    }.create()

    override suspend fun fetch(artifact: Artifact<LocalArtifactConfig>) {
        val projectDirectory = dataDirectory.resolve(artifact.id)
        projectDirectory.createDirectories()
        val projectFile = projectDirectory.resolve("project.json")

        val pattern = artifact.config.namePattern.toRegex()

        val source = Path.of(artifact.config.source)
        if (!source.isDirectory()) {
            logger.warn { "Unable to fetch artifact ${artifact.config}. Source directory ${artifact.config.source} doesn't exist." }
            return
        }

        val variants = mutableListOf<Project.Variant>()
        for (file in source.listDirectoryEntries()) {
            if (!file.isRegularFile()) {
                continue
            }

            val matchResult = pattern.find(file.name)
            if (matchResult != null) {
                val version = matchResult.groupValues[1]
                variants.add(Project.Variant(version, file.name))
            }
        }

        val project = Project(variants)
        projectFile.bufferedWriter().use {
            gson.toJson(project, it)
        }
    }

    override fun availableVersions(artifact: Artifact<LocalArtifactConfig>): List<String> {
        val projectDirectory = dataDirectory.resolve(artifact.id)
        projectDirectory.createDirectories()
        val projectFile = projectDirectory.resolve("project.json")
        if (projectFile.notExists()) {
            return emptyList()
        }

        projectFile.bufferedReader().use {
            return gson.fromJson<Project>(it, Project::class.java).variants.map(Project.Variant::version)
        }

        return emptyList()
    }

    override suspend fun installArtifactVariant(artifact: Artifact<LocalArtifactConfig>, version: String, experimental: Boolean): ArtifactVariant<LocalArtifactConfig>? {
        val projectDirectory = dataDirectory.resolve(artifact.id)
        projectDirectory.createDirectories()
        val projectFile = projectDirectory.resolve("project.json")
        if (projectFile.notExists()) {
            return null
        }

        projectFile.bufferedReader().use {
            val variant = gson.fromJson<Project>(it, Project::class.java).variants.find { it.version == version } ?: return null
            val srcPath = Path.of(artifact.config.source, variant.filename)
            val dstPath = projectDirectory.resolve(version).resolve(variant.filename)
            dstPath.parent.createDirectories()
            Files.copy(srcPath, dstPath, StandardCopyOption.REPLACE_EXISTING)
            return ArtifactVariant(artifact, variant.version, variant.filename)
        }
    }

    override fun artifactVariant(artifact: Artifact<LocalArtifactConfig>, version: String): ArtifactVariant<LocalArtifactConfig>? {
        val projectDirectory = dataDirectory.resolve(artifact.id)
        projectDirectory.createDirectories()
        val projectFile = projectDirectory.resolve("project.json")
        if (projectFile.notExists()) {
            return null
        }

        projectFile.bufferedReader().use {
            val variant = gson.fromJson<Project>(it, Project::class.java).variants.find { it.version == version } ?: return null
            return ArtifactVariant(artifact, variant.version, variant.filename)
        }
    }

    override fun copyArtifactVariantTo(artifactVariant: ArtifactVariant<LocalArtifactConfig>, destination: Path): Result<Unit> {
        val artifact = artifactVariant.artifact
        val projectDirectory = dataDirectory.resolve(artifact.id)
        projectDirectory.createDirectories()
        val projectFile = projectDirectory.resolve("project.json")
        if (projectFile.notExists()) {
            return Result.failure(RuntimeException("Artifact '${artifact.id}' is not installed."))
        }

        projectFile.bufferedReader().use {
            val variant = gson.fromJson<Project>(it, Project::class.java).variants.find { it.version == artifactVariant.version }
            if (variant == null) {
                return Result.failure(RuntimeException("Artifact '${artifact.id}' is not installed."))
            }

            val srcPath = projectDirectory.resolve(variant.version).resolve(variant.filename)
            if (srcPath.notExists()) {
                return Result.failure(RuntimeException("Version '${artifactVariant.version}' of artifact '${artifact.id}' is not installed."))
            }

            try {
                destination.parent.createDirectories()
            } catch (exception: Exception) {
                return Result.failure(exception)
            }
            Files.copy(srcPath, destination, StandardCopyOption.REPLACE_EXISTING)
            return Result.success(Unit)
        }
    }

    @JvmRecord
    data class Project(
        val variants: List<Variant>,
    ) {

        @JvmRecord
        data class Variant(
            val version: String,
            val filename: String,
        )
    }

    companion object {
        private val logger = KotlinLogging.logger {}
    }
}
