package net.voxelpi.voxcloud.controller.artifact.source.fabric

import com.google.gson.reflect.TypeToken
import net.voxelpi.mclib.api.util.gsonTypeTokenOf
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.controller.api.artifact.ArtifactDefinition
import net.voxelpi.voxcloud.controller.api.artifact.source.ArtifactDataSnapshot
import net.voxelpi.voxcloud.controller.api.artifact.source.ArtifactFileData
import net.voxelpi.voxcloud.controller.api.artifact.source.ArtifactSource
import net.voxelpi.voxcloud.controller.util.FabricMetaDownloadsAPI
import net.voxelpi.voxcloud.controller.util.sha256
import java.nio.file.Path
import java.time.Instant
import kotlin.io.path.createDirectories
import kotlin.io.path.div
import kotlin.io.path.relativeTo
import kotlin.reflect.typeOf

object FabricArtifactSource : ArtifactSource<FabricArtifactConfig, FabricArtifactData, FabricArtifactFilter, FabricArtifactFileMeta, FabricArtifactVersion>(FabricArtifactSource.ID, typeOf<FabricArtifact>()) {

    const val ID = "fabric"

    override val definitionTypeToken: TypeToken<ArtifactDefinition<FabricArtifactConfig>> = gsonTypeTokenOf()
    override val dataSnapshotTypeToken: TypeToken<ArtifactDataSnapshot<FabricArtifactData>> = gsonTypeTokenOf()
    override val filterTypeToken: TypeToken<FabricArtifactFilter> = gsonTypeTokenOf()
    override val fileMetaTypeToken: TypeToken<FabricArtifactFileMeta> = gsonTypeTokenOf()
    override val versionTypeToken: TypeToken<FabricArtifactVersion> = gsonTypeTokenOf()

    override suspend fun fetchArtifactData(config: FabricArtifactConfig, previousData: ArtifactDataSnapshot<FabricArtifactData>?, artifactDirectory: Path): Result<FabricArtifactData> = runCatching {
        val gameVersions = FabricMetaDownloadsAPI.gameVersions()
        val loaderVersions = FabricMetaDownloadsAPI.loaderVersions()
        val installerVersions = FabricMetaDownloadsAPI.installerVersions()
        return@runCatching FabricArtifactData(
            gameVersions = gameVersions.map(FabricMetaDownloadsAPI.GameVersionInfo::version),
            loaderVersions = loaderVersions.map(FabricMetaDownloadsAPI.LoaderVersionInfo::version),
            installerVersions = installerVersions.map(FabricMetaDownloadsAPI.InstallerVersionInfo::version),
            recommendedLoaderVersion = (loaderVersions.firstOrNull(FabricMetaDownloadsAPI.LoaderVersionInfo::stable) ?: loaderVersions.first()).version,
            recommendedInstallerVersion = (installerVersions.firstOrNull(FabricMetaDownloadsAPI.InstallerVersionInfo::stable) ?: installerVersions.first()).version,
        )
    }

    override suspend fun installVersion(
        artifactConfig: FabricArtifactConfig,
        artifactData: FabricArtifactData,
        artifactVersion: FabricArtifactVersion,
        repositoryDirectory: Path,
    ): Result<ArtifactFileData<FabricArtifactFileMeta>> = runCatching {
        check(artifactVersion.gameVersion in artifactData.gameVersions) { "Game version ${artifactVersion.gameVersion} doesn't exist in the database" }
        check(artifactVersion.loaderVersion in artifactData.loaderVersions) { "Loader version ${artifactVersion.loaderVersion} doesn't exist in the database" }
        check(artifactVersion.installerVersion in artifactData.installerVersions) { "Installer version ${artifactVersion.installerVersion} doesn't exist in the database" }

        val targetDirectory = repositoryDirectory / artifactVersion.gameVersion
        targetDirectory.createDirectories()

        val path = if (artifactConfig.nameTemplate != null) {
            val filename = artifactConfig.nameTemplate
                .replace("{game_version}", artifactVersion.gameVersion)
                .replace("{loader_version}", artifactVersion.loaderVersion)
                .replace("{installer_version}", artifactVersion.installerVersion)

            FabricMetaDownloadsAPI.downloadServerLauncher(
                gameVersion = artifactVersion.gameVersion,
                loaderVersion = artifactVersion.loaderVersion,
                installerVersion = artifactVersion.installerVersion,
                targetDirectory / filename,
            ).getOrElse {
                throw IllegalStateException("Failed to download artifact file", it)
            }
        } else {
            FabricMetaDownloadsAPI.downloadServerLauncher(
                gameVersion = artifactVersion.gameVersion,
                loaderVersion = artifactVersion.loaderVersion,
                installerVersion = artifactVersion.installerVersion,
                targetDirectory,
            ).getOrElse {
                throw IllegalStateException("Failed to download artifact file", it)
            }
        }

        ArtifactFileData(
            path.relativeTo(repositoryDirectory),
            Instant.now(),
            path.sha256(),
            FabricArtifactFileMeta(artifactVersion.gameVersion, artifactVersion.loaderVersion, artifactVersion.installerVersion)
        )
    }

    override fun supportedPlatforms(config: FabricArtifactConfig, fileMeta: FabricArtifactFileMeta): Set<InstancePlatform> {
        return setOf(InstancePlatform.Server.Fabric)
    }

    override fun isVersionAvailable(config: FabricArtifactConfig, data: FabricArtifactData, version: FabricArtifactVersion): Boolean {
        return version.gameVersion in data.gameVersions && version.loaderVersion in data.loaderVersions && version.installerVersion in data.installerVersions
    }

    override fun isVersionAccepted(config: FabricArtifactConfig, data: FabricArtifactData, filter: FabricArtifactFilter, version: FabricArtifactVersion): Boolean {
        if (filter.useRecommendedLoader && version.loaderVersion != data.recommendedLoaderVersion) {
            return false
        }
        if (filter.useRecommendedInstaller && version.installerVersion != data.recommendedInstallerVersion) {
            return false
        }
        return version.gameVersion == filter.gameVersion
    }

    override fun laterVersion(config: FabricArtifactConfig, data: FabricArtifactData, version1: FabricArtifactVersion, version2: FabricArtifactVersion): FabricArtifactVersion {
        return when {
            // First check the game version.
            version1.gameVersion > version2.gameVersion -> version1
            version1.gameVersion < version2.gameVersion -> version2

            // Next check the loader version.
            version1.loaderVersion > version2.loaderVersion -> version1
            version1.loaderVersion < version2.loaderVersion -> version2

            // Lastly check the installer version.
            version1.installerVersion > version2.installerVersion -> version1
            version1.installerVersion < version2.installerVersion -> version2

            // The versions match.
            else -> version1
        }
    }

    override fun latestInstalledVersion(
        config: FabricArtifactConfig,
        data: FabricArtifactData,
        versions: Map<FabricArtifactVersion, ArtifactFileData<FabricArtifactFileMeta>>,
        filter: FabricArtifactFilter,
    ): FabricArtifactVersion? {
        val installedVersions = versions.keys.filter { isVersionAccepted(config, data, filter, it) }
        val maxLoaderVersion = installedVersions.maxOfOrNull { it.loaderVersion } ?: return null
        return installedVersions.filter { it.loaderVersion == maxLoaderVersion }.maxByOrNull { it.installerVersion }
    }

    override fun latestAvailableVersion(config: FabricArtifactConfig, data: FabricArtifactData, filter: FabricArtifactFilter): FabricArtifactVersion? {
        if (filter.gameVersion !in data.gameVersions) {
            return null
        }

        val loaderVersion = if (filter.useRecommendedLoader) {
            data.recommendedLoaderVersion
        } else {
            data.loaderVersions.first()
        }
        val installerVersion = if (filter.useRecommendedInstaller) {
            data.recommendedInstallerVersion
        } else {
            data.installerVersions.first()
        }

        return FabricArtifactVersion(filter.gameVersion, loaderVersion, installerVersion)
    }
}
