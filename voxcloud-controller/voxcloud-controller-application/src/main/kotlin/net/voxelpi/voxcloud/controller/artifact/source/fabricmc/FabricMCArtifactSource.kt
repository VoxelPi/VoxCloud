package net.voxelpi.voxcloud.controller.artifact.source.fabricmc

import com.google.gson.FieldNamingPolicy
import com.google.gson.GsonBuilder
import net.voxelpi.voxcloud.controller.api.artifact.Artifact
import net.voxelpi.voxcloud.controller.api.artifact.ArtifactSource
import net.voxelpi.voxcloud.controller.api.artifact.ArtifactVariant
import net.voxelpi.voxcloud.controller.util.FabricMCDownloadsAPI
import java.io.IOException
import java.nio.file.Path
import kotlin.io.path.bufferedReader
import kotlin.io.path.bufferedWriter
import kotlin.io.path.copyTo
import kotlin.io.path.createDirectories
import kotlin.io.path.isDirectory
import kotlin.io.path.notExists
import kotlin.reflect.jvm.javaType
import kotlin.reflect.typeOf

class FabricMCArtifactSource(
    dataDirectory: Path,
) : ArtifactSource<FabricMCArtifactConfig>("fabricmc", FabricMCArtifactConfig::class, dataDirectory) {

    private val projectDirectory = dataDirectory.resolve("fabric")

    private val gson = GsonBuilder().apply {
        setPrettyPrinting()
        setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES)
    }.create()

    override suspend fun fetch(artifact: Artifact<FabricMCArtifactConfig>) {
        projectDirectory.createDirectories()
        val projectFile = projectDirectory.resolve("project.json")

        val versions = FabricMCDownloadsAPI.gameVersions()
        projectFile.bufferedWriter().use {
            gson.toJson(versions, it)
        }
    }

    override fun availableVersions(artifact: Artifact<FabricMCArtifactConfig>): List<String> {
        projectDirectory.createDirectories()
        val projectFile = projectDirectory.resolve("project.json")
        if (projectFile.notExists()) {
            return emptyList()
        }

        projectFile.bufferedReader().use {
            return gson.fromJson<List<FabricMCDownloadsAPI.GameVersion>>(it, typeOf<List<FabricMCDownloadsAPI.GameVersion>>().javaType)
                .filter(FabricMCDownloadsAPI.GameVersion::stable)
                .map(FabricMCDownloadsAPI.GameVersion::version)
        }

        return emptyList()
    }

    override suspend fun installArtifactVariant(artifact: Artifact<FabricMCArtifactConfig>, version: String, experimental: Boolean): ArtifactVariant<FabricMCArtifactConfig>? {
        projectDirectory.createDirectories()
        val versionDirectory = projectDirectory.resolve(version)
        versionDirectory.createDirectories()

        try {
            FabricMCDownloadsAPI.downloadFabricServer(version, artifact.config.loaderVersion, artifact.config.installerVersion, versionDirectory)
        } catch (exception: Exception) {
            throw RuntimeException("Failed to install fabric server artifact $version", exception)
        }
        return ArtifactVariant(artifact, version, "fabric-server.jar")
    }

    override fun artifactVariant(artifact: Artifact<FabricMCArtifactConfig>, version: String): ArtifactVariant<FabricMCArtifactConfig>? {
        val versionDirectory = projectDirectory.resolve(version)
        if (!versionDirectory.isDirectory()) {
            return null
        }

        return ArtifactVariant(artifact, version, "fabric-server.jar")
    }

    override fun copyArtifactVariantTo(artifactVariant: ArtifactVariant<FabricMCArtifactConfig>, destination: Path): Result<Unit> {
        val versionDirectory = projectDirectory.resolve(artifactVariant.version)
        if (!versionDirectory.isDirectory()) {
            return Result.failure(Exception("Artifact ${artifactVariant.artifact.id} version $versionDirectory is not installed"))
        }

        try {
            versionDirectory.resolve(artifactVariant.filename).copyTo(destination, overwrite = true)
        } catch (exception: IOException) {
            return Result.failure(exception)
        }
        return Result.success(Unit)
    }
}
