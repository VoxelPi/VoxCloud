package net.voxelpi.voxcloud.controller.artifact.source.modrinth

import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import net.voxelpi.mclib.api.util.gsonTypeTokenOf
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.controller.api.artifact.ArtifactDefinition
import net.voxelpi.voxcloud.controller.api.artifact.source.ArtifactCatalogSnapshot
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

object ModrinthArtifactSource : ArtifactSource<ModrinthArtifactConfig, ModrinthArtifactCatalog, ModrinthArtifactFilter, ModrinthArtifactFileMeta, ModrinthArtifactVersion>(ModrinthArtifactSource.ID, typeOf<ModrinthArtifact>()) {

    const val ID = "modrinth"

    override val definitionTypeToken: TypeToken<ArtifactDefinition<ModrinthArtifactConfig>> = gsonTypeTokenOf()
    override val catalogSnapshotTypeToken: TypeToken<ArtifactCatalogSnapshot<ModrinthArtifactCatalog>> = gsonTypeTokenOf()
    override val filterTypeToken: TypeToken<ModrinthArtifactFilter> = gsonTypeTokenOf()
    override val fileMetaTypeToken: TypeToken<ModrinthArtifactFileMeta> = gsonTypeTokenOf()
    override val versionTypeToken: TypeToken<ModrinthArtifactVersion> = gsonTypeTokenOf()

    override suspend fun fetchArtifactCatalog(config: ModrinthArtifactConfig, previousCatalog: ArtifactCatalogSnapshot<ModrinthArtifactCatalog>?, artifactDirectory: Path): Result<ModrinthArtifactCatalog> = runCatching {
        coroutineScope {
            val project = async { ModrinthAPI.project(config.project) }
            val versions = async { ModrinthAPI.projectVersions(config.project) }
            ModrinthArtifactCatalog(project.await()!!, versions.await()!!.associateBy { it.id })
        }
    }

    override suspend fun installVersion(
        config: ModrinthArtifactConfig,
        catalog: ModrinthArtifactCatalog,
        version: ModrinthArtifactVersion,
        repositoryDirectory: Path,
    ): Result<ArtifactFileData<ModrinthArtifactFileMeta>> = runCatching {
        val versionInfo = catalog.versions[version.version]
            ?: throw IllegalStateException("Version ${version.version} doesn't exist in the database")

        check(versionInfo.versionNumber == version.versionNumber) { "Version ${version.version} is not compatible with version ${version.versionNumber}" }

        val directory = repositoryDirectory / versionInfo.id
        directory.createDirectories()

        val path = if (config.nameTemplate != null) {
            val filename = config.nameTemplate
                .replace("{version}", versionInfo.id)
                .replace("{version_number}", versionInfo.versionNumber)

            ModrinthAPI.downloadVersionFile(versionInfo.primaryFile, directory / filename).getOrElse {
                throw IllegalStateException("Failed to download artifact file", it)
            }
        } else {
            ModrinthAPI.downloadVersionFile(versionInfo.primaryFile, directory).getOrElse {
                throw IllegalStateException("Failed to download artifact file", it)
            }
        }

        ArtifactFileData(
            path.relativeTo(repositoryDirectory),
            Instant.now(),
            path.sha256(),
            ModrinthArtifactFileMeta(versionInfo)
        )
    }

    override fun supportedPlatforms(config: ModrinthArtifactConfig, fileMeta: ModrinthArtifactFileMeta): Set<InstancePlatform> {
        return fileMeta.version.loaders.mapNotNull(this::platformFromLoader).toSet()
    }

    override fun isVersionAvailable(config: ModrinthArtifactConfig, catalog: ModrinthArtifactCatalog, version: ModrinthArtifactVersion): Boolean {
        val versionInfo = catalog.versions[version.version] ?: return false
        return version.versionNumber == versionInfo.versionNumber
    }

    override fun isVersionAccepted(config: ModrinthArtifactConfig, catalog: ModrinthArtifactCatalog, filter: ModrinthArtifactFilter, version: ModrinthArtifactVersion): Boolean {
        val versionInfo = catalog.versions[version.version] ?: return false
        return filter.gameVersion in versionInfo.gameVersions && filter.loader in versionInfo.loaders && versionInfo.versionType.isAtLeast(filter.versionType)
    }

    override fun laterVersion(config: ModrinthArtifactConfig, catalog: ModrinthArtifactCatalog, version1: ModrinthArtifactVersion, version2: ModrinthArtifactVersion): ModrinthArtifactVersion {
        val version1Info = catalog.versions[version1.version] ?: throw IllegalStateException("Version ${version1.version} doesn't exist in the database")
        val version2Info = catalog.versions[version2.version] ?: throw IllegalStateException("Version ${version2.version} doesn't exist in the database")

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

    override fun latestInstalledVersion(config: ModrinthArtifactConfig, catalog: ModrinthArtifactCatalog, versions: Map<ModrinthArtifactVersion, ArtifactFileData<ModrinthArtifactFileMeta>>, filter: ModrinthArtifactFilter): ModrinthArtifactVersion? {
        val installedVersions = versions.filter { isVersionAccepted(config, catalog, filter, it.key) }
        val maxVersionNumber = installedVersions.keys.maxOfOrNull(ModrinthArtifactVersion::versionNumber) ?: return null
        return installedVersions.filter { it.key.versionNumber == maxVersionNumber }.maxByOrNull { it.value.meta.version.datePublished }?.key
    }

    override fun latestAvailableVersion(config: ModrinthArtifactConfig, catalog: ModrinthArtifactCatalog, filter: ModrinthArtifactFilter): ModrinthArtifactVersion? {
        val availableVersions = catalog.versions.values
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
