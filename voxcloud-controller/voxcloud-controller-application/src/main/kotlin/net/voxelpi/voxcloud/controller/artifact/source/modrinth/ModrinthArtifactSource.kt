package net.voxelpi.voxcloud.controller.artifact.source.modrinth

import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import net.voxelpi.mclib.api.util.gsonTypeTokenOf
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.controller.api.artifact.ArtifactDefinition
import net.voxelpi.voxcloud.controller.api.artifact.catalog.ArtifactCatalogSnapshot
import net.voxelpi.voxcloud.controller.api.artifact.repository.ArtifactInstallation
import net.voxelpi.voxcloud.controller.api.artifact.source.ArtifactSource
import net.voxelpi.voxcloud.controller.util.ModrinthAPI
import java.nio.file.Path
import kotlin.io.path.createParentDirectories
import kotlin.reflect.typeOf

object ModrinthArtifactSource : ArtifactSource<ModrinthArtifactConfig, ModrinthArtifactCatalogState, ModrinthArtifactFilter, ModrinthArtifactInstallationMeta, ModrinthArtifactVersion>(ModrinthArtifactSource.ID, typeOf<ModrinthArtifact>()) {

    const val ID = "modrinth"

    override val definitionTypeToken: TypeToken<ArtifactDefinition<ModrinthArtifactConfig>> = gsonTypeTokenOf()
    override val catalogSnapshotTypeToken: TypeToken<ArtifactCatalogSnapshot<ModrinthArtifactCatalogState>> = gsonTypeTokenOf()
    override val filterTypeToken: TypeToken<ModrinthArtifactFilter> = gsonTypeTokenOf()
    override val fileMetaTypeToken: TypeToken<ModrinthArtifactInstallationMeta> = gsonTypeTokenOf()
    override val versionTypeToken: TypeToken<ModrinthArtifactVersion> = gsonTypeTokenOf()

    override suspend fun fetchCatalogState(config: ModrinthArtifactConfig, previousState: ModrinthArtifactCatalogState?): Result<ModrinthArtifactCatalogState> = runCatching {
        coroutineScope {
            val project = async { ModrinthAPI.project(config.project) }
            val versions = async { ModrinthAPI.projectVersions(config.project) }
            ModrinthArtifactCatalogState(project.await()!!, versions.await()!!.associateBy { it.id })
        }
    }

    override suspend fun downloadVersion(
        config: ModrinthArtifactConfig,
        catalog: ModrinthArtifactCatalogState,
        version: ModrinthArtifactVersion,
        destination: Path,
    ): Result<ModrinthArtifactInstallationMeta> = runCatching {
        val versionInfo = catalog.versions[version.id]
            ?: throw IllegalStateException("Version ${version.id} doesn't exist in the database")
        check(versionInfo.versionNumber == version.versionNumber) { "Version ${version.id} is not compatible with version ${version.versionNumber}" }

        // Download artifact file.
        destination.createParentDirectories()
        val _ = ModrinthAPI.downloadVersionFile(versionInfo.primaryFile, destination).getOrElse {
            throw IllegalStateException("Failed to download artifact file", it)
        }

        return@runCatching ModrinthArtifactInstallationMeta(versionInfo)
    }

    override fun repositoryVersionDirectory(id: String, config: ModrinthArtifactConfig, catalog: ModrinthArtifactCatalogState, version: ModrinthArtifactVersion): Path {
        return Path.of(version.id)
    }

    override fun repositoryVersionInstallationFile(id: String, config: ModrinthArtifactConfig, catalog: ModrinthArtifactCatalogState, version: ModrinthArtifactVersion): String {
        return (config.nameTemplate ?: "{id}-{version_number}.jar")
            .replace("{id}", id)
            .replace("{version_id}", version.id)
            .replace("{version_number}", version.versionNumber)
    }

    override fun supportedPlatforms(config: ModrinthArtifactConfig, fileMeta: ModrinthArtifactInstallationMeta): Set<InstancePlatform> {
        return fileMeta.versionInfo.loaders.mapNotNull(this::platformFromLoader).toSet()
    }

    override fun isVersionInCatalog(config: ModrinthArtifactConfig, catalog: ModrinthArtifactCatalogState, version: ModrinthArtifactVersion): Boolean {
        val versionInfo = catalog.versions[version.id] ?: return false
        return version.versionNumber == versionInfo.versionNumber
    }

    override fun doesFilterAcceptVersion(config: ModrinthArtifactConfig, catalog: ModrinthArtifactCatalogState, filter: ModrinthArtifactFilter, version: ModrinthArtifactVersion): Boolean {
        val versionInfo = catalog.versions[version.id] ?: return false
        return filter.gameVersion in versionInfo.gameVersions && filter.loader in versionInfo.loaders && versionInfo.versionType.isAtLeast(filter.versionType)
    }

    override fun selectNewerVersion(config: ModrinthArtifactConfig, catalog: ModrinthArtifactCatalogState, version1: ModrinthArtifactVersion, version2: ModrinthArtifactVersion): ModrinthArtifactVersion {
        val version1Info = catalog.versions[version1.id] ?: throw IllegalStateException("Version ${version1.id} doesn't exist in the database")
        val version2Info = catalog.versions[version2.id] ?: throw IllegalStateException("Version ${version2.id} doesn't exist in the database")

        return when {
            // First check version number.
            version1Info.versionNumber > version2Info.versionNumber -> version1
            version1Info.versionNumber < version2Info.versionNumber -> version2

            // Next check publish date.
            version1Info.datePublished > version2Info.datePublished -> version1
            version1Info.datePublished < version2Info.datePublished -> version2

            // Versions match.
            else -> version1
        }
    }

    override fun selectNewestInstalledVersion(
        config: ModrinthArtifactConfig,
        catalog: ModrinthArtifactCatalogState,
        installedVersions: Iterable<Pair<ModrinthArtifactVersion, ArtifactInstallation<ModrinthArtifactInstallationMeta>>>,
    ): ModrinthArtifactVersion? {
        val versions = installedVersions.map { it.first }
        val maxVersionNumber = versions.maxOfOrNull(ModrinthArtifactVersion::versionNumber) ?: return null
        return installedVersions.filter { it.first.versionNumber == maxVersionNumber }.maxByOrNull { it.second.meta.versionInfo.datePublished }?.first
    }

    override fun newestCatalogVersion(config: ModrinthArtifactConfig, catalog: ModrinthArtifactCatalogState, filter: ModrinthArtifactFilter): ModrinthArtifactVersion? {
        val availableVersions = catalog.versions.values
            .filter { filter.gameVersion in it.gameVersions && filter.loader in it.loaders && it.versionType.isAtLeast(filter.versionType) }
        val maxVersionNumber = availableVersions.maxOfOrNull(ModrinthAPI.VersionInfo::versionNumber) ?: return null

        val maxAvailableVersion = availableVersions
            .filter { it.versionNumber == maxVersionNumber }
            .maxByOrNull(ModrinthAPI.VersionInfo::datePublished) ?: return null

        return ModrinthArtifactVersion(maxAvailableVersion.versionNumber, maxAvailableVersion.id)
    }

    override fun jvmParameters(config: ModrinthArtifactConfig, catalog: ModrinthArtifactCatalogState, version: ModrinthArtifactVersion): List<String> {
        return emptyList()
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
