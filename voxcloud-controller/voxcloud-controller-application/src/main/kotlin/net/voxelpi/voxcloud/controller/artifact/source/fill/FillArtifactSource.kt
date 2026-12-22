package net.voxelpi.voxcloud.controller.artifact.source.fill

import com.google.gson.reflect.TypeToken
import io.github.oshai.kotlinlogging.KotlinLogging
import net.voxelpi.mclib.api.util.gsonTypeTokenOf
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.controller.api.artifact.ArtifactDefinition
import net.voxelpi.voxcloud.controller.api.artifact.catalog.ArtifactCatalogSnapshot
import net.voxelpi.voxcloud.controller.api.artifact.repository.ArtifactInstallation
import net.voxelpi.voxcloud.controller.api.artifact.source.ArtifactSource
import net.voxelpi.voxcloud.controller.util.FIllDownloadsAPI
import java.nio.file.Path
import kotlin.io.path.createParentDirectories
import kotlin.reflect.typeOf

object FillArtifactSource : ArtifactSource<FillArtifactConfig, FillArtifactCatalogState, FillArtifactFilter, FillArtifactInstallationMeta, FillArtifactVersion>(FillArtifactSource.ID, typeOf<FillArtifact>()) {

    const val ID = "fill"

    override val definitionTypeToken: TypeToken<ArtifactDefinition<FillArtifactConfig>> = gsonTypeTokenOf()
    override val catalogSnapshotTypeToken: TypeToken<ArtifactCatalogSnapshot<FillArtifactCatalogState>> = gsonTypeTokenOf()
    override val filterTypeToken: TypeToken<FillArtifactFilter> = gsonTypeTokenOf()
    override val fileMetaTypeToken: TypeToken<FillArtifactInstallationMeta> = gsonTypeTokenOf()
    override val versionTypeToken: TypeToken<FillArtifactVersion> = gsonTypeTokenOf()

    val logger = KotlinLogging.logger {}

    override suspend fun fetchCatalogState(config: FillArtifactConfig, previousState: FillArtifactCatalogState?): Result<FillArtifactCatalogState> = runCatching {
        val versions = FIllDownloadsAPI.projectVersions(config.project).associateBy { it.version.id }
        val previousBuilds = previousState?.builds ?: emptyMap()

        val builds = previousBuilds.toMutableMap()

        val versionsBuildsToFetch = mutableSetOf<String>()
        for ((versionId, version) in versions) {
            // Get the previously downloaded builds from the version.
            val previousVersionBuilds = previousBuilds[versionId]?.keys?.toSet() ?: emptySet()

            // Get the list of builds from the just fetched version info.
            val newBuilds = version.builds.toSet()

            // Mark the version to be fetched if there are any missing builds.
            val missingBuilds = newBuilds - previousVersionBuilds
            if (missingBuilds.isNotEmpty()) {
                versionsBuildsToFetch.add(versionId)
            }
        }

        // logger.debug { "downloading the builds of ${versionsBuildsToFetch.size} versions: ${versionsBuildsToFetch.joinToString(", ", "[", "]")}" }

        for (version in versionsBuildsToFetch) {
            val versionBuilds = FIllDownloadsAPI.projectVersionBuilds(config.project, version).associateBy { it.id }
            builds[version] = versionBuilds
        }

        return@runCatching FillArtifactCatalogState(
            versions = versions,
            builds = builds
        )
    }

    override suspend fun downloadVersion(
        config: FillArtifactConfig,
        catalog: FillArtifactCatalogState,
        version: FillArtifactVersion,
        destination: Path,
    ): Result<FillArtifactInstallationMeta> = runCatching {
        val versionInfo = catalog.versions[version.version]
            ?: throw IllegalStateException("Version ${version.version} doesn't exist in the database")

        val build = catalog.builds[version.version]!![version.build]
            ?: throw IllegalStateException("Build ${version.build} for version ${version.version} doesn't exist in the database")

        val download = build.downloads[version.download]
            ?: throw IllegalStateException("Download '${version.download}' of build ${version.build} of version ${version.version} doesn't exist in the database")

        destination.createParentDirectories()
        val _ = FIllDownloadsAPI.downloadProjectVersionBuild(download, destination).getOrElse {
            throw IllegalStateException("Failed to download artifact file", it)
        }

        return@runCatching FillArtifactInstallationMeta(versionInfo.version, build, version.download)
    }

    override fun repositoryVersionDirectory(
        id: String,
        config: FillArtifactConfig,
        catalog: FillArtifactCatalogState,
        version: FillArtifactVersion,
    ): Path {
        return if (config.perBuildFolders) {
            Path.of(version.version, version.build.toString())
        } else {
            Path.of(version.version)
        }
    }

    override fun repositoryVersionInstallationFile(
        id: String,
        config: FillArtifactConfig,
        catalog: FillArtifactCatalogState,
        version: FillArtifactVersion,
    ): String {
        return (config.nameTemplate ?: "{id}-{version}+build.{build}+{download}.jar")
            .replace("{id}", id)
            .replace("{version}", version.version)
            .replace("{build}", version.build.toString())
            .replace("{download}", version.download)
    }

    override fun supportedPlatforms(config: FillArtifactConfig, fileMeta: FillArtifactInstallationMeta): Set<InstancePlatform> {
        val platform = when (config.project) {
            "paper", "folia" -> InstancePlatform.Server.Paper
            "velocity" -> InstancePlatform.Proxy.Velocity
            else -> throw IllegalStateException("Unknown fill project '${config.project}'")
        }
        return setOf(platform)
    }

    override fun isVersionInCatalog(config: FillArtifactConfig, catalog: FillArtifactCatalogState, version: FillArtifactVersion): Boolean {
        return version.download in (catalog.builds[version.version]?.get(version.build)?.downloads?.keys ?: emptySet())
    }

    override fun doesFilterAcceptVersion(config: FillArtifactConfig, catalog: FillArtifactCatalogState, filter: FillArtifactFilter, version: FillArtifactVersion): Boolean {
        val buildData = catalog.builds[version.version]?.get(version.build) ?: return false
        return version.version == filter.version && version.download == filter.download && buildData.channel.isAtLeast(filter.channel)
    }

    override fun selectNewerVersion(config: FillArtifactConfig, catalog: FillArtifactCatalogState, version1: FillArtifactVersion, version2: FillArtifactVersion): FillArtifactVersion {
        return when {
            // Check that versions are comparable.
            version1.download != version2.download -> throw IllegalArgumentException("Versions are not comparable as they use different downloads")

            // First check the version.
            version1.version > version2.version -> version1
            version1.version < version2.version -> version2

            // Then check the build.
            version1.build > version2.build -> version1
            version1.build < version2.build -> version2

            // The versions match.
            else -> version1
        }
    }

    override fun selectNewestInstalledVersion(
        config: FillArtifactConfig,
        catalog: FillArtifactCatalogState,
        installedVersions: Iterable<Pair<FillArtifactVersion, ArtifactInstallation<FillArtifactInstallationMeta>>>,
    ): FillArtifactVersion? {
        val versions = installedVersions.map { it.first }
        return versions.maxByOrNull { it.build }
    }

    override fun newestCatalogVersion(config: FillArtifactConfig, catalog: FillArtifactCatalogState, filter: FillArtifactFilter): FillArtifactVersion? {
        val versionData = catalog.builds[filter.version] ?: return null

        val maxBuildWithDownload = versionData
            .filter { filter.download in it.value.downloads && it.value.channel.isAtLeast(filter.channel) }
            .keys
            .maxOrNull() ?: return null
        return FillArtifactVersion(filter.version, maxBuildWithDownload, filter.download)
    }

    override fun jvmParameters(config: FillArtifactConfig, catalog: FillArtifactCatalogState, version: FillArtifactVersion): List<String> {
        val presetId = config.jvmOptionsPreset ?: return emptyList()
        return catalog.versions[version.version]?.version?.java?.flags?.get(presetId) ?: emptyList()
    }
}
