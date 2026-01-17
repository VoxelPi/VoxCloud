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
import kotlin.reflect.typeOf

object ModrinthArtifactSource : ArtifactSource<ModrinthArtifactConfig, ModrinthArtifactData, ModrinthArtifactFilter, ModrinthArtifactFileMeta, ModrinthArtifactVersion>(ModrinthArtifactSource.ID, typeOf<ModrinthArtifact>()) {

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

        check(version.versionNumber == artifactVersion.versionNumber) { "Version ${artifactVersion.version} is not compatible with version ${artifactVersion.versionNumber}" }

        val directory = repositoryDirectory / version.id
        directory.createDirectories()

        val path = if (artifactConfig.nameTemplate != null) {
            val filename = artifactConfig.nameTemplate
                .replace("{version}", version.id)
                .replace("{version_number}", version.versionNumber)

            ModrinthAPI.downloadVersionFile(version.primaryFile, directory / filename).getOrElse {
                throw IllegalStateException("Failed to download artifact file", it)
            }
        } else {
            ModrinthAPI.downloadVersionFile(version.primaryFile, directory).getOrElse {
                throw IllegalStateException("Failed to download artifact file", it)
            }
        }

        ArtifactFileData(
            path.relativeTo(repositoryDirectory),
            Instant.now(),
            path.sha256(),
            ModrinthArtifactFileMeta(version)
        )
    }

    override fun supportedPlatforms(config: ModrinthArtifactConfig, fileMeta: ModrinthArtifactFileMeta): Set<InstancePlatform> {
        return fileMeta.version.loaders.mapNotNull(this::platformFromLoader).toSet()
    }

    override fun isVersionAvailable(config: ModrinthArtifactConfig, data: ModrinthArtifactData, version: ModrinthArtifactVersion): Boolean {
        val versionData = data.versions[version.version] ?: return false
        return version.versionNumber == versionData.versionNumber
    }

    override fun isVersionAccepted(config: ModrinthArtifactConfig, data: ModrinthArtifactData, filter: ModrinthArtifactFilter, version: ModrinthArtifactVersion): Boolean {
        val versionData = data.versions[version.version] ?: return false
        return filter.gameVersion in versionData.gameVersions && filter.loader in versionData.loaders && versionData.versionType.isAtLeast(filter.versionType)
    }

    override fun laterVersion(config: ModrinthArtifactConfig, data: ModrinthArtifactData, version1: ModrinthArtifactVersion, version2: ModrinthArtifactVersion): ModrinthArtifactVersion {
        val version1Data = data.versions[version1.version] ?: throw IllegalStateException("Version ${version1.version} doesn't exist in the database")
        val version2Data = data.versions[version2.version] ?: throw IllegalStateException("Version ${version2.version} doesn't exist in the database")

        return when {
            // First check version number.
            version1Data.versionNumber > version2Data.versionNumber -> version1
            version1Data.versionNumber < version2Data.versionNumber -> version2

            // Next check publish date.
            version1Data.datePublished > version2Data.datePublished -> version1
            version1Data.datePublished < version2Data.datePublished -> version2

            // Versions match.
            else -> version1
        }
    }

    override fun latestInstalledVersion(config: ModrinthArtifactConfig, data: ModrinthArtifactData, versions: Map<ModrinthArtifactVersion, ArtifactFileData<ModrinthArtifactFileMeta>>, filter: ModrinthArtifactFilter): ModrinthArtifactVersion? {
        val installedVersions = versions.filter { isVersionAccepted(config, data, filter, it.key) }
        val maxVersionNumber = installedVersions.keys.maxOfOrNull(ModrinthArtifactVersion::versionNumber) ?: return null
        return installedVersions.filter { it.key.versionNumber == maxVersionNumber }.maxByOrNull { it.value.meta.version.datePublished }?.key
    }

    override fun latestAvailableVersion(config: ModrinthArtifactConfig, data: ModrinthArtifactData, filter: ModrinthArtifactFilter): ModrinthArtifactVersion? {
        val availableVersions = data.versions.values
            .filter { filter.gameVersion in it.gameVersions && filter.loader in it.loaders && it.versionType.isAtLeast(filter.versionType) }
        val maxVersionNumber = availableVersions.maxOfOrNull(ModrinthAPI.VersionInfo::versionNumber) ?: return null

        val maxAvailableVersion = availableVersions
            .filter { it.versionNumber == maxVersionNumber }
            .maxByOrNull(ModrinthAPI.VersionInfo::datePublished) ?: return null

        return ModrinthArtifactVersion(maxAvailableVersion.versionNumber, maxAvailableVersion.id)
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
