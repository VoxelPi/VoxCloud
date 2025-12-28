package net.voxelpi.voxcloud.controller.artifact.source.modrinth

import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import net.voxelpi.mclib.api.util.gsonTypeTokenOf
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.controller.api.artifact.ArtifactDefinition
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
    override val filterTypeToken: TypeToken<ModrinthArtifactFilter> = gsonTypeTokenOf()
    override val fileMetaTypeToken: TypeToken<ModrinthArtifactFileMeta> = gsonTypeTokenOf()
    override val versionTypeToken: TypeToken<ModrinthArtifactVersion> = gsonTypeTokenOf()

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

    override fun isVersionAvailable(config: ModrinthArtifactConfig, data: ModrinthArtifactData, version: ModrinthArtifactVersion): Boolean {
        return version.filename in (data.versions[version.version]?.files?.map { it.filename } ?: emptyList())
    }

    override fun isVersionAccepted(config: ModrinthArtifactConfig, data: ModrinthArtifactData, filter: ModrinthArtifactFilter, version: ModrinthArtifactVersion): Boolean {
        val versionData = data.versions[version.version] ?: return false
        return filter.gameVersion in versionData.gameVersions && filter.platform in versionData.loaders.map(::platformFromLoader).toSet()
    }

    override fun laterVersion(config: ModrinthArtifactConfig, data: ModrinthArtifactData, version1: ModrinthArtifactVersion, version2: ModrinthArtifactVersion): ModrinthArtifactVersion {
        val version1Data = data.versions[version1.version] ?: throw IllegalStateException("Version ${version1.version} doesn't exist in the database")
        val version2Data = data.versions[version2.version] ?: throw IllegalStateException("Version ${version2.version} doesn't exist in the database")

        return when {
            version1Data.datePublished > version2Data.datePublished -> version1
            version1Data.datePublished < version2Data.datePublished -> version2
            else -> version1
        }
    }

    override fun latestInstalledVersion(config: ModrinthArtifactConfig, data: ModrinthArtifactData, versions: Map<ModrinthArtifactVersion, ArtifactFileData<ModrinthArtifactFileMeta>>, filter: ModrinthArtifactFilter): ModrinthArtifactVersion? {
        val installedVersions = versions.filter { isVersionAccepted(config, data, filter, it.key) }
        return installedVersions.maxBy { it.value.meta.version.versionNumber }.key
    }

    override fun latestAvailableVersion(config: ModrinthArtifactConfig, data: ModrinthArtifactData, filter: ModrinthArtifactFilter): ModrinthArtifactVersion? {
        val maxAvailableVersion = data.versions.values
            .filter { filter.gameVersion in it.gameVersions && filter.platform in it.loaders.map(::platformFromLoader).toSet() }
            .maxBy { it.datePublished }
        return ModrinthArtifactVersion(maxAvailableVersion.id, maxAvailableVersion.primaryFile.filename)
    }

    private fun platformFromLoader(loader: String): InstancePlatform? {
        return when (loader) {
            "paper", "bukkit", "spigot" -> InstancePlatform.Server.Paper
            "fabric" -> InstancePlatform.Server.Fabric
            "velocity" -> InstancePlatform.Proxy.Velocity
            else -> null
        }
    }
}
