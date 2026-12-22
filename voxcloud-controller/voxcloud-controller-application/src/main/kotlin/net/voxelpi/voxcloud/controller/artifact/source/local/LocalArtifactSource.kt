package net.voxelpi.voxcloud.controller.artifact.source.local

import com.google.gson.reflect.TypeToken
import io.github.z4kn4fein.semver.Version
import kotlinx.io.IOException
import net.voxelpi.mclib.api.util.gsonTypeTokenOf
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.controller.api.artifact.ArtifactDefinition
import net.voxelpi.voxcloud.controller.api.artifact.catalog.ArtifactCatalogSnapshot
import net.voxelpi.voxcloud.controller.api.artifact.repository.ArtifactInstallation
import net.voxelpi.voxcloud.controller.api.artifact.source.ArtifactSource
import net.voxelpi.voxcloud.controller.util.sha256
import java.nio.file.Path
import kotlin.io.path.absolute
import kotlin.io.path.copyTo
import kotlin.io.path.createParentDirectories
import kotlin.io.path.isRegularFile
import kotlin.io.path.listDirectoryEntries
import kotlin.io.path.name
import kotlin.reflect.typeOf

object LocalArtifactSource : ArtifactSource<LocalArtifactConfig, LocalArtifactCatalogState, LocalArtifactFilter, LocalArtifactInstallationMeta, LocalArtifactVersion>(LocalArtifactSource.ID, typeOf<LocalArtifact>()) {

    const val ID = "local"

    override val definitionTypeToken: TypeToken<ArtifactDefinition<LocalArtifactConfig>> = gsonTypeTokenOf()
    override val catalogSnapshotTypeToken: TypeToken<ArtifactCatalogSnapshot<LocalArtifactCatalogState>> = gsonTypeTokenOf()
    override val filterTypeToken: TypeToken<LocalArtifactFilter> = gsonTypeTokenOf()
    override val fileMetaTypeToken: TypeToken<LocalArtifactInstallationMeta> = gsonTypeTokenOf()
    override val versionTypeToken: TypeToken<LocalArtifactVersion> = gsonTypeTokenOf()

    override suspend fun fetchCatalogState(config: LocalArtifactConfig, previousState: LocalArtifactCatalogState?): Result<LocalArtifactCatalogState> = runCatching {
        val variantData = mutableMapOf<String, LocalArtifactCatalogState.Variant>()
        for ((variantId, variant) in config.variants) {
            val variantDictionary = variant.path
            val variantPattern = variant.namePattern.toRegex()

            val variantVersions = mutableMapOf<String, LocalArtifactCatalogState.Version>()
            for (file in variantDictionary.listDirectoryEntries()) {
                if (!file.isRegularFile()) {
                    continue
                }

                val match = variantPattern.matchEntire(file.name) ?: continue
                val version = match.groups["version"]?.value ?: run {
                    throw IllegalStateException("Artifact name pattern is missing version group.")
                }
                val versionData = LocalArtifactCatalogState.Version(
                    version,
                    file,
                    file.sha256(),
                )
                variantVersions[versionData.version] = versionData
            }

            variantData[variantId] = LocalArtifactCatalogState.Variant(variantId, variantVersions)
        }

        LocalArtifactCatalogState(variantData)
    }

    override suspend fun downloadVersion(
        config: LocalArtifactConfig,
        catalog: LocalArtifactCatalogState,
        version: LocalArtifactVersion,
        destination: Path,
    ): Result<LocalArtifactInstallationMeta> = runCatching {
        val variant = catalog.variants[version.variant]
            ?: throw IllegalStateException("Variant ${version.variant} doesn't exist in the database")
        val variantVersion = variant.versions[version.version]
            ?: throw IllegalStateException("Version ${version.version} of variant ${version.variant} doesn't exist in the database")
        val sourcePath = variantVersion.path

        // Copy artifact file.
        destination.createParentDirectories()
        try {
            sourcePath.copyTo(destination, overwrite = true)
        } catch (exception: IOException) {
            throw IllegalStateException("Failed to copy artifact file \"${sourcePath.absolute().normalize()}\"", exception)
        }

        return@runCatching LocalArtifactInstallationMeta(version.variant, version.version, sourcePath.absolute().normalize())
    }

    override fun repositoryVersionDirectory(id: String, config: LocalArtifactConfig, catalog: LocalArtifactCatalogState, version: LocalArtifactVersion): Path {
        return Path.of(version.variant)
    }

    override fun repositoryVersionInstallationFile(id: String, config: LocalArtifactConfig, catalog: LocalArtifactCatalogState, version: LocalArtifactVersion): String {
        val variant = config.variants[version.variant]
            ?: throw IllegalStateException("Variant $id/${version.variant} doesn't exist in the repository")

        return (variant.nameTemplate ?: "{id}-{variant}-{version}.jar")
            .replace("{id}", id)
            .replace("{variant}", version.variant)
            .replace("{version}", version.version)
    }

    override fun supportedPlatforms(config: LocalArtifactConfig, fileMeta: LocalArtifactInstallationMeta): Set<InstancePlatform> {
        val variant = config.variants[fileMeta.variant] ?: throw IllegalStateException("Unknown artifact variant '${fileMeta.variant}'")
        return setOf(variant.platform)
    }

    override fun isVersionInCatalog(config: LocalArtifactConfig, catalog: LocalArtifactCatalogState, version: LocalArtifactVersion): Boolean {
        return version.version in (catalog.variants[version.variant]?.versions?.keys ?: emptySet())
    }

    override fun doesFilterAcceptVersion(config: LocalArtifactConfig, catalog: LocalArtifactCatalogState, filter: LocalArtifactFilter, version: LocalArtifactVersion): Boolean {
        return version.variant == filter.variant
    }

    override fun selectNewerVersion(config: LocalArtifactConfig, catalog: LocalArtifactCatalogState, version1: LocalArtifactVersion, version2: LocalArtifactVersion): LocalArtifactVersion {
        val semver1 = Version.parse(version1.version, strict = false)
        val semver2 = Version.parse(version2.version, strict = false)

        return when {
            // Check that versions are comparable.
            version1.variant != version2.variant -> throw IllegalArgumentException("Versions are not comparable as they use different downloads")

            // Compare the version.

            semver1 > semver2 -> version1
            semver1 < semver2 -> version2

            // The versions match.
            else -> version1
        }
    }

    override fun selectNewestInstalledVersion(
        config: LocalArtifactConfig,
        catalog: LocalArtifactCatalogState,
        installedVersions: Iterable<Pair<LocalArtifactVersion, ArtifactInstallation<LocalArtifactInstallationMeta>>>,
    ): LocalArtifactVersion? {
        val versions = installedVersions.map { it.first }
        return versions.maxByOrNull { it.version }
    }

    override fun newestCatalogVersion(config: LocalArtifactConfig, catalog: LocalArtifactCatalogState, filter: LocalArtifactFilter): LocalArtifactVersion? {
        val maxVersion = catalog.variants[filter.variant]?.versions?.keys?.maxByOrNull { Version.parse(it, false) } ?: return null
        return LocalArtifactVersion(filter.variant, maxVersion)
    }

    override fun jvmParameters(config: LocalArtifactConfig, catalog: LocalArtifactCatalogState, version: LocalArtifactVersion): List<String> {
        return emptyList()
    }
}
