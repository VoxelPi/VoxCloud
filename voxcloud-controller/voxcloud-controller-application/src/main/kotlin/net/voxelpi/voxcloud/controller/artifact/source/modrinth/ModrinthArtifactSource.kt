package net.voxelpi.voxcloud.controller.artifact.source.modrinth

import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import net.voxelpi.mclib.api.util.gsonTypeTokenOf
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.controller.api.artifact.ArtifactDefinition
import net.voxelpi.voxcloud.controller.api.artifact.ArtifactTag
import net.voxelpi.voxcloud.controller.api.artifact.source.ArtifactDataSnapshot
import net.voxelpi.voxcloud.controller.api.artifact.source.ArtifactFileData
import net.voxelpi.voxcloud.controller.api.artifact.source.ArtifactSource
import net.voxelpi.voxcloud.controller.util.ModrinthAPI
import net.voxelpi.voxcloud.controller.util.sha256
import java.nio.file.Path
import java.time.Instant
import kotlin.io.path.createDirectories
import kotlin.io.path.div
import kotlin.io.path.relativeTo

object ModrinthArtifactSource : ArtifactSource<ModrinthArtifactConfig, ModrinthArtifactData, ModrinthArtifactFilter, ModrinthArtifactFileMeta, ModrinthArtifactVersion>(ModrinthArtifactSource.ID) {

    const val ID = "modrinth"

    override val definitionTypeToken: TypeToken<ArtifactDefinition<ModrinthArtifactConfig>> = gsonTypeTokenOf()
    override val dataSnapshotTypeToken: TypeToken<ArtifactDataSnapshot<ModrinthArtifactData>> = gsonTypeTokenOf()
    override val tagsTypeToken: TypeToken<Map<String, ArtifactTag<ModrinthArtifactFilter, ModrinthArtifactVersion>>> = gsonTypeTokenOf()
    override val fileDataTypeToken: TypeToken<ArtifactFileData<ModrinthArtifactFileMeta>> = gsonTypeTokenOf()
    override val fileMetaTypeToken: TypeToken<ModrinthArtifactFileMeta> = gsonTypeTokenOf()

    override suspend fun fetchArtifactData(config: ModrinthArtifactConfig, previousData: ArtifactDataSnapshot<ModrinthArtifactData>?, artifactDirectory: Path): Result<ModrinthArtifactData> = runCatching {
        coroutineScope {
            val project = async { ModrinthAPI.project(config.project) }
            val versions = async { ModrinthAPI.projectVersions(config.project) }
            ModrinthArtifactData(project.await()!!, versions.await()!!.associateBy { it.id })
        }
    }

    override suspend fun installVersion(
        artifactConfig: ModrinthArtifactConfig,
        artifactData: ModrinthArtifactData,
        artifactVersion: ModrinthArtifactVersion,
        repositoryDirectory: Path,
    ): Result<ArtifactFileData<ModrinthArtifactFileMeta>> = runCatching {
        val version = artifactData.versions[artifactVersion.version]
            ?: throw IllegalStateException("Version ${artifactVersion.version} doesn't exist in the database")

        val download = version.files.find { it.filename == artifactVersion.filename }
            ?: throw IllegalStateException("Download '${artifactVersion.filename}' of version ${artifactVersion.version} doesn't exist in the database")

        val directory = repositoryDirectory / version.id
        directory.createDirectories()

        val path = if (artifactConfig.nameTemplate != null) {
            val filename = artifactConfig.nameTemplate
                .replace("{version}", version.id)
                .replace("{version_number}", version.versionNumber)

            ModrinthAPI.downloadVersionFile(download, directory / filename).getOrElse {
                throw IllegalStateException("Failed to download artifact file", it)
            }
        } else {
            ModrinthAPI.downloadVersionFile(download, directory).getOrElse {
                throw IllegalStateException("Failed to download artifact file", it)
            }
        }

        ArtifactFileData(
            path.relativeTo(repositoryDirectory),
            Instant.now(),
            path.sha256(),
            ModrinthArtifactFileMeta(version, download)
        )
    }

    override fun supportedPlatforms(config: ModrinthArtifactConfig, fileMeta: ModrinthArtifactFileMeta): Set<InstancePlatform> {
        return fileMeta.version.loaders.mapNotNull(this::platformFromLoader).toSet()
    }

    private fun platformFromLoader(platform: String): InstancePlatform? {
        return when (platform) {
            "paper", "bukkit", "spigot" -> InstancePlatform.Server.Paper
            "fabric" -> InstancePlatform.Server.Fabric
            "velocity" -> InstancePlatform.Proxy.Velocity
            else -> null
        }
    }
}
