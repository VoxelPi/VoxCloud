package net.voxelpi.voxcloud.controller.artifact.source.fabric

import com.google.gson.reflect.TypeToken
import net.voxelpi.mclib.api.util.gsonTypeTokenOf
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.controller.api.artifact.ArtifactDefinition
import net.voxelpi.voxcloud.controller.api.artifact.source.ArtifactCatalogSnapshot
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

object FabricArtifactSource : ArtifactSource<FabricArtifactConfig, FabricArtifactCatalog, FabricArtifactFilter, FabricArtifactFileMeta, FabricArtifactVersion>(FabricArtifactSource.ID, typeOf<FabricArtifact>()) {

    const val ID = "fabric"

    override val definitionTypeToken: TypeToken<ArtifactDefinition<FabricArtifactConfig>> = gsonTypeTokenOf()
    override val catalogSnapshotTypeToken: TypeToken<ArtifactCatalogSnapshot<FabricArtifactCatalog>> = gsonTypeTokenOf()
    override val filterTypeToken: TypeToken<FabricArtifactFilter> = gsonTypeTokenOf()
    override val fileMetaTypeToken: TypeToken<FabricArtifactFileMeta> = gsonTypeTokenOf()
    override val versionTypeToken: TypeToken<FabricArtifactVersion> = gsonTypeTokenOf()

    override suspend fun fetchArtifactCatalog(config: FabricArtifactConfig, previousCatalog: ArtifactCatalogSnapshot<FabricArtifactCatalog>?, artifactDirectory: Path): Result<FabricArtifactCatalog> = runCatching {
        val gameVersions = FabricMetaDownloadsAPI.gameVersions()
        val loaderVersions = FabricMetaDownloadsAPI.loaderVersions()
        val installerVersions = FabricMetaDownloadsAPI.installerVersions()
        return@runCatching FabricArtifactCatalog(
            gameVersions = gameVersions.map(FabricMetaDownloadsAPI.GameVersionInfo::version),
            loaderVersions = loaderVersions.map(FabricMetaDownloadsAPI.LoaderVersionInfo::version),
            installerVersions = installerVersions.map(FabricMetaDownloadsAPI.InstallerVersionInfo::version),
            recommendedLoaderVersion = (loaderVersions.firstOrNull(FabricMetaDownloadsAPI.LoaderVersionInfo::stable) ?: loaderVersions.first()).version,
            recommendedInstallerVersion = (installerVersions.firstOrNull(FabricMetaDownloadsAPI.InstallerVersionInfo::stable) ?: installerVersions.first()).version,
        )
    }

    override suspend fun installVersion(
        config: FabricArtifactConfig,
        catalog: FabricArtifactCatalog,
        version: FabricArtifactVersion,
        repositoryDirectory: Path,
    ): Result<ArtifactFileData<FabricArtifactFileMeta>> = runCatching {
        check(version.gameVersion in catalog.gameVersions) { "Game version ${version.gameVersion} doesn't exist in the database" }
        check(version.loaderVersion in catalog.loaderVersions) { "Loader version ${version.loaderVersion} doesn't exist in the database" }
        check(version.installerVersion in catalog.installerVersions) { "Installer version ${version.installerVersion} doesn't exist in the database" }

        val targetDirectory = repositoryDirectory / version.gameVersion
        targetDirectory.createDirectories()

        val path = if (config.nameTemplate != null) {
            val filename = config.nameTemplate
                .replace("{game_version}", version.gameVersion)
                .replace("{loader_version}", version.loaderVersion)
                .replace("{installer_version}", version.installerVersion)

            FabricMetaDownloadsAPI.downloadServerLauncher(
                gameVersion = version.gameVersion,
                loaderVersion = version.loaderVersion,
                installerVersion = version.installerVersion,
                targetDirectory / filename,
            ).getOrElse {
                throw IllegalStateException("Failed to download artifact file", it)
            }
        } else {
            FabricMetaDownloadsAPI.downloadServerLauncher(
                gameVersion = version.gameVersion,
                loaderVersion = version.loaderVersion,
                installerVersion = version.installerVersion,
                targetDirectory,
            ).getOrElse {
                throw IllegalStateException("Failed to download artifact file", it)
            }
        }

        ArtifactFileData(
            path.relativeTo(repositoryDirectory),
            Instant.now(),
            path.sha256(),
            FabricArtifactFileMeta(version.gameVersion, version.loaderVersion, version.installerVersion)
        )
    }

    override fun supportedPlatforms(config: FabricArtifactConfig, fileMeta: FabricArtifactFileMeta): Set<InstancePlatform> {
        return setOf(InstancePlatform.Server.Fabric)
    }

    override fun isVersionAvailable(config: FabricArtifactConfig, catalog: FabricArtifactCatalog, version: FabricArtifactVersion): Boolean {
        return version.gameVersion in catalog.gameVersions && version.loaderVersion in catalog.loaderVersions && version.installerVersion in catalog.installerVersions
    }

    override fun isVersionAccepted(config: FabricArtifactConfig, catalog: FabricArtifactCatalog, filter: FabricArtifactFilter, version: FabricArtifactVersion): Boolean {
        if (filter.useRecommendedLoader && version.loaderVersion != catalog.recommendedLoaderVersion) {
            return false
        }
        if (filter.useRecommendedInstaller && version.installerVersion != catalog.recommendedInstallerVersion) {
            return false
        }
        return version.gameVersion == filter.gameVersion
    }

    override fun laterVersion(config: FabricArtifactConfig, catalog: FabricArtifactCatalog, version1: FabricArtifactVersion, version2: FabricArtifactVersion): FabricArtifactVersion {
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
        catalog: FabricArtifactCatalog,
        versions: Map<FabricArtifactVersion, ArtifactFileData<FabricArtifactFileMeta>>,
        filter: FabricArtifactFilter,
    ): FabricArtifactVersion? {
        val installedVersions = versions.keys.filter { isVersionAccepted(config, catalog, filter, it) }
        val maxLoaderVersion = installedVersions.maxOfOrNull { it.loaderVersion } ?: return null
        return installedVersions.filter { it.loaderVersion == maxLoaderVersion }.maxByOrNull { it.installerVersion }
    }

    override fun latestAvailableVersion(config: FabricArtifactConfig, catalog: FabricArtifactCatalog, filter: FabricArtifactFilter): FabricArtifactVersion? {
        if (filter.gameVersion !in catalog.gameVersions) {
            return null
        }

        val loaderVersion = if (filter.useRecommendedLoader) {
            catalog.recommendedLoaderVersion
        } else {
            catalog.loaderVersions.first()
        }
        val installerVersion = if (filter.useRecommendedInstaller) {
            catalog.recommendedInstallerVersion
        } else {
            catalog.installerVersions.first()
        }

        return FabricArtifactVersion(filter.gameVersion, loaderVersion, installerVersion)
    }
}
