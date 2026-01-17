package net.voxelpi.voxcloud.controller.artifact.source.fill

import com.google.gson.reflect.TypeToken
import io.github.oshai.kotlinlogging.KotlinLogging
import net.voxelpi.mclib.api.util.gsonTypeTokenOf
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.controller.api.artifact.ArtifactDefinition
import net.voxelpi.voxcloud.controller.api.artifact.source.ArtifactDataSnapshot
import net.voxelpi.voxcloud.controller.api.artifact.source.ArtifactFileData
import net.voxelpi.voxcloud.controller.api.artifact.source.ArtifactSource
import net.voxelpi.voxcloud.controller.util.FIllDownloadsAPI
import java.nio.file.Path
import java.time.Instant
import kotlin.io.path.createDirectories
import kotlin.io.path.div
import kotlin.io.path.relativeTo
import kotlin.reflect.typeOf

object FillArtifactSource : ArtifactSource<FillArtifactConfig, FillArtifactData, FillArtifactFilter, FillArtifactFileMeta, FillArtifactVersion>(FillArtifactSource.ID, typeOf<FillArtifact>()) {

    const val ID = "fill"

    override val definitionTypeToken: TypeToken<ArtifactDefinition<FillArtifactConfig>> = gsonTypeTokenOf()
    override val dataSnapshotTypeToken: TypeToken<ArtifactDataSnapshot<FillArtifactData>> = gsonTypeTokenOf()
    override val filterTypeToken: TypeToken<FillArtifactFilter> = gsonTypeTokenOf()
    override val fileMetaTypeToken: TypeToken<FillArtifactFileMeta> = gsonTypeTokenOf()
    override val versionTypeToken: TypeToken<FillArtifactVersion> = gsonTypeTokenOf()

    val logger = KotlinLogging.logger {}

    override suspend fun fetchArtifactData(config: FillArtifactConfig, previousData: ArtifactDataSnapshot<FillArtifactData>?, artifactDirectory: Path): Result<FillArtifactData> = runCatching {
        val versions = FIllDownloadsAPI.projectVersions(config.project).associateBy { it.version.id }
        val previousBuilds = previousData?.data?.builds ?: emptyMap()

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

        return@runCatching FillArtifactData(
            versions = versions,
            builds = builds
        )
    }

    override suspend fun installVersion(
        artifactConfig: FillArtifactConfig,
        artifactData: FillArtifactData,
        artifactVersion: FillArtifactVersion,
        repositoryDirectory: Path,
    ): Result<ArtifactFileData<FillArtifactFileMeta>> = runCatching {
        val version = artifactData.versions[artifactVersion.version]
            ?: throw IllegalStateException("Version ${artifactVersion.version} doesn't exist in the database")

        val build = artifactData.builds[artifactVersion.version]!![artifactVersion.build]
            ?: throw IllegalStateException("Build ${artifactVersion.build} for version ${artifactVersion.version} doesn't exist in the database")

        val download = build.downloads[artifactVersion.download]
            ?: throw IllegalStateException("Download '${artifactVersion.download}' of build ${artifactVersion.build} of version ${artifactVersion.version} doesn't exist in the database")

        val directory = repositoryDirectory / artifactVersion.version
        directory.createDirectories()

        val (path, sha256) = if (artifactConfig.nameTemplate != null) {
            val filename = artifactConfig.nameTemplate
                .replace("{version}", artifactVersion.version)
                .replace("{build}", artifactVersion.build.toString())

            FIllDownloadsAPI.downloadProjectVersionBuild(download, directory / filename).getOrElse {
                throw IllegalStateException("Failed to download artifact file", it)
            }
        } else {
            FIllDownloadsAPI.downloadProjectVersionBuild(download, directory).getOrElse {
                throw IllegalStateException("Failed to download artifact file", it)
            }
        }

        ArtifactFileData(
            path.relativeTo(repositoryDirectory),
            Instant.now(),
            sha256,
            FillArtifactFileMeta(version.version, build, artifactVersion.download),
        )
    }

    override fun supportedPlatforms(config: FillArtifactConfig, fileMeta: FillArtifactFileMeta): Set<InstancePlatform> {
        val platform = when (config.project) {
            "paper", "folia" -> InstancePlatform.Server.Paper
            "velocity" -> InstancePlatform.Proxy.Velocity
            else -> throw IllegalStateException("Unknown fill project '${config.project}'")
        }
        return setOf(platform)
    }

    override fun isVersionAvailable(config: FillArtifactConfig, data: FillArtifactData, version: FillArtifactVersion): Boolean {
        return version.download in (data.builds[version.version]?.get(version.build)?.downloads?.keys ?: emptySet())
    }

    override fun isVersionAccepted(config: FillArtifactConfig, data: FillArtifactData, filter: FillArtifactFilter, version: FillArtifactVersion): Boolean {
        val buildData = data.builds[version.version]?.get(version.build) ?: return false
        return version.version == filter.version && version.download == filter.download && buildData.channel.isAtLeast(filter.channel)
    }

    override fun laterVersion(config: FillArtifactConfig, data: FillArtifactData, version1: FillArtifactVersion, version2: FillArtifactVersion): FillArtifactVersion {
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

    override fun latestInstalledVersion(
        config: FillArtifactConfig,
        data: FillArtifactData,
        versions: Map<FillArtifactVersion, ArtifactFileData<FillArtifactFileMeta>>,
        filter: FillArtifactFilter,
    ): FillArtifactVersion? {
        return versions.keys.filter { isVersionAccepted(config, data, filter, it) }.maxByOrNull { it.build }
    }

    override fun latestAvailableVersion(config: FillArtifactConfig, data: FillArtifactData, filter: FillArtifactFilter): FillArtifactVersion? {
        val versionData = data.builds[filter.version] ?: return null

        val maxBuildWithDownload = versionData
            .filter { filter.download in it.value.downloads && it.value.channel.isAtLeast(filter.channel) }
            .keys
            .maxOrNull() ?: return null
        return FillArtifactVersion(filter.version, maxBuildWithDownload, filter.download)
    }
}
