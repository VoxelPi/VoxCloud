package net.voxelpi.voxcloud.controller.artifact.source.fabric

import com.google.gson.reflect.TypeToken
import net.voxelpi.mclib.api.util.gsonTypeTokenOf
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.controller.api.artifact.ArtifactDefinition
import net.voxelpi.voxcloud.controller.api.artifact.catalog.ArtifactCatalogSnapshot
import net.voxelpi.voxcloud.controller.api.artifact.repository.ArtifactInstallation
import net.voxelpi.voxcloud.controller.api.artifact.source.ArtifactSource
import net.voxelpi.voxcloud.controller.util.FabricMetaDownloadsAPI
import java.nio.file.Path
import kotlin.io.path.createParentDirectories
import kotlin.reflect.typeOf

object FabricArtifactSource : ArtifactSource<FabricArtifactConfig, FabricArtifactCatalogState, FabricArtifactFilter, FabricArtifactInstallationMeta, FabricArtifactVersion>(FabricArtifactSource.ID, typeOf<FabricArtifact>()) {

    const val ID = "fabric"

    override val definitionTypeToken: TypeToken<ArtifactDefinition<FabricArtifactConfig>> = gsonTypeTokenOf()
    override val catalogSnapshotTypeToken: TypeToken<ArtifactCatalogSnapshot<FabricArtifactCatalogState>> = gsonTypeTokenOf()
    override val filterTypeToken: TypeToken<FabricArtifactFilter> = gsonTypeTokenOf()
    override val fileMetaTypeToken: TypeToken<FabricArtifactInstallationMeta> = gsonTypeTokenOf()
    override val versionTypeToken: TypeToken<FabricArtifactVersion> = gsonTypeTokenOf()

    override suspend fun fetchCatalogState(config: FabricArtifactConfig, previousState: FabricArtifactCatalogState?): Result<FabricArtifactCatalogState> = runCatching {
        val gameVersions = FabricMetaDownloadsAPI.gameVersions()
        val loaderVersions = FabricMetaDownloadsAPI.loaderVersions()
        val installerVersions = FabricMetaDownloadsAPI.installerVersions()
        return@runCatching FabricArtifactCatalogState(
            gameVersions = gameVersions.map(FabricMetaDownloadsAPI.GameVersionInfo::version),
            loaderVersions = loaderVersions.map(FabricMetaDownloadsAPI.LoaderVersionInfo::version),
            installerVersions = installerVersions.map(FabricMetaDownloadsAPI.InstallerVersionInfo::version),
            recommendedLoaderVersion = (loaderVersions.firstOrNull(FabricMetaDownloadsAPI.LoaderVersionInfo::stable) ?: loaderVersions.first()).version,
            recommendedInstallerVersion = (installerVersions.firstOrNull(FabricMetaDownloadsAPI.InstallerVersionInfo::stable) ?: installerVersions.first()).version,
        )
    }

    override suspend fun downloadVersion(
        config: FabricArtifactConfig,
        catalog: FabricArtifactCatalogState,
        version: FabricArtifactVersion,
        destination: Path,
    ): Result<FabricArtifactInstallationMeta> = runCatching {
        check(version.gameVersion in catalog.gameVersions) { "Game version ${version.gameVersion} doesn't exist in the database" }
        check(version.loaderVersion in catalog.loaderVersions) { "Loader version ${version.loaderVersion} doesn't exist in the database" }
        check(version.installerVersion in catalog.installerVersions) { "Installer version ${version.installerVersion} doesn't exist in the database" }

        destination.createParentDirectories()
        val _ = FabricMetaDownloadsAPI.downloadServerLauncher(
            gameVersion = version.gameVersion,
            loaderVersion = version.loaderVersion,
            installerVersion = version.installerVersion,
            destination,
        ).getOrElse {
            throw IllegalStateException("Failed to download artifact file", it)
        }
        return@runCatching FabricArtifactInstallationMeta(version.gameVersion, version.loaderVersion, version.installerVersion)
    }

    override fun repositoryVersionDirectory(
        id: String,
        config: FabricArtifactConfig,
        catalog: FabricArtifactCatalogState,
        version: FabricArtifactVersion,
    ): Path {
        return Path.of(version.gameVersion)
    }

    override fun repositoryVersionInstallationFile(
        id: String,
        config: FabricArtifactConfig,
        catalog: FabricArtifactCatalogState,
        version: FabricArtifactVersion,
    ): String {
        return (config.nameTemplate ?: "{id}-{game_version}-{loader_version}-{installer_version}.jar")
            .replace("{id}", id)
            .replace("{game_version}", version.gameVersion)
            .replace("{loader_version}", version.loaderVersion)
            .replace("{installer_version}", version.installerVersion)
    }

    override fun supportedPlatforms(config: FabricArtifactConfig, fileMeta: FabricArtifactInstallationMeta): Set<InstancePlatform> {
        return setOf(InstancePlatform.Server.Fabric)
    }

    override fun isVersionInCatalog(config: FabricArtifactConfig, catalog: FabricArtifactCatalogState, version: FabricArtifactVersion): Boolean {
        return version.gameVersion in catalog.gameVersions && version.loaderVersion in catalog.loaderVersions && version.installerVersion in catalog.installerVersions
    }

    override fun doesFilterAcceptVersion(config: FabricArtifactConfig, catalog: FabricArtifactCatalogState, filter: FabricArtifactFilter, version: FabricArtifactVersion): Boolean {
        if (filter.useRecommendedLoader && version.loaderVersion != catalog.recommendedLoaderVersion) {
            return false
        }
        if (filter.useRecommendedInstaller && version.installerVersion != catalog.recommendedInstallerVersion) {
            return false
        }
        return version.gameVersion == filter.gameVersion
    }

    override fun selectNewerVersion(config: FabricArtifactConfig, catalog: FabricArtifactCatalogState, version1: FabricArtifactVersion, version2: FabricArtifactVersion): FabricArtifactVersion {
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

    override fun selectNewestInstalledVersion(
        config: FabricArtifactConfig,
        catalog: FabricArtifactCatalogState,
        installedVersions: Iterable<Pair<FabricArtifactVersion, ArtifactInstallation<FabricArtifactInstallationMeta>>>,
    ): FabricArtifactVersion? {
        val versions = installedVersions.map { it.first }
        val maxLoaderVersion = versions.maxOfOrNull { it.loaderVersion } ?: return null
        return versions.filter { it.loaderVersion == maxLoaderVersion }.maxByOrNull { it.installerVersion }
    }

    override fun newestCatalogVersion(config: FabricArtifactConfig, catalog: FabricArtifactCatalogState, filter: FabricArtifactFilter): FabricArtifactVersion? {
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

    override fun jvmParameters(config: FabricArtifactConfig, catalog: FabricArtifactCatalogState, version: FabricArtifactVersion): List<String> {
        return emptyList()
    }
}
