package net.voxelpi.voxcloud.controller.artifact.source.local

import com.google.gson.reflect.TypeToken
import io.github.z4kn4fein.semver.Version
import net.voxelpi.mclib.api.util.gsonTypeTokenOf
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.controller.api.artifact.ArtifactDefinition
import net.voxelpi.voxcloud.controller.api.artifact.source.ArtifactDataSnapshot
import net.voxelpi.voxcloud.controller.api.artifact.source.ArtifactFileData
import net.voxelpi.voxcloud.controller.api.artifact.source.ArtifactSource
import net.voxelpi.voxcloud.controller.util.sha256
import java.nio.file.Path
import java.time.Instant
import kotlin.io.path.absolute
import kotlin.io.path.copyTo
import kotlin.io.path.createDirectories
import kotlin.io.path.div
import kotlin.io.path.isRegularFile
import kotlin.io.path.listDirectoryEntries
import kotlin.io.path.name
import kotlin.io.path.relativeTo
import kotlin.reflect.typeOf

object LocalArtifactSource : ArtifactSource<LocalArtifactConfig, LocalArtifactData, LocalArtifactFilter, LocalArtifactFileMeta, LocalArtifactVersion>(LocalArtifactSource.ID, typeOf<LocalArtifact>()) {

    const val ID = "local"

    override val definitionTypeToken: TypeToken<ArtifactDefinition<LocalArtifactConfig>> = gsonTypeTokenOf()
    override val dataSnapshotTypeToken: TypeToken<ArtifactDataSnapshot<LocalArtifactData>> = gsonTypeTokenOf()
    override val filterTypeToken: TypeToken<LocalArtifactFilter> = gsonTypeTokenOf()
    override val fileMetaTypeToken: TypeToken<LocalArtifactFileMeta> = gsonTypeTokenOf()
    override val versionTypeToken: TypeToken<LocalArtifactVersion> = gsonTypeTokenOf()

    override suspend fun fetchArtifactData(config: LocalArtifactConfig, previousData: ArtifactDataSnapshot<LocalArtifactData>?, artifactDirectory: Path): Result<LocalArtifactData> = runCatching {
        val variantData = mutableMapOf<String, LocalArtifactData.Variant>()
        for ((variantId, variant) in config.variants) {
            val variantDictionary = variant.path
            val variantPattern = variant.namePattern.toRegex()

            val variantVersions = mutableMapOf<String, LocalArtifactData.Version>()
            for (file in variantDictionary.listDirectoryEntries()) {
                if (!file.isRegularFile()) {
                    continue
                }

                val match = variantPattern.matchEntire(file.name) ?: continue
                val version = match.groups["version"]?.value ?: run {
                    throw IllegalStateException("Artifact name pattern is missing version group.")
                }
                val versionData = LocalArtifactData.Version(
                    version,
                    file,
                    file.sha256(),
                )
                variantVersions[versionData.version] = versionData
            }

            variantData[variantId] = LocalArtifactData.Variant(variantId, variantVersions)
        }

        LocalArtifactData(variantData)
    }

    override suspend fun installVersion(
        artifactConfig: LocalArtifactConfig,
        artifactData: LocalArtifactData,
        artifactVersion: LocalArtifactVersion,
        repositoryDirectory: Path,
    ): Result<ArtifactFileData<LocalArtifactFileMeta>> = runCatching {
        val variant = artifactData.variants[artifactVersion.variant]
            ?: throw IllegalStateException("Variant ${artifactVersion.variant} doesn't exist in the database")

        val version = variant.versions[artifactVersion.version]
            ?: throw IllegalStateException("Version ${artifactVersion.version} of variant ${artifactVersion.variant} doesn't exist in the database")

        val sourcePath = version.path

        val targetDirectory = repositoryDirectory / variant.id
        targetDirectory.createDirectories()

        val nameTemplate = artifactConfig.variants[variant.id]?.nameTemplate
        val filename = nameTemplate?.replace("{variant}", variant.id)?.replace("{version}", version.version) ?: version.path.name
        val targetPath = repositoryDirectory / variant.id / filename
        sourcePath.copyTo(targetPath, overwrite = true)

        ArtifactFileData(
            targetPath.relativeTo(repositoryDirectory),
            Instant.now(),
            targetPath.sha256(),
            LocalArtifactFileMeta(artifactVersion.variant, artifactVersion.version, sourcePath.absolute().normalize())
        )
    }

    override fun supportedPlatforms(config: LocalArtifactConfig, fileMeta: LocalArtifactFileMeta): Set<InstancePlatform> {
        val variant = config.variants[fileMeta.variant] ?: throw IllegalStateException("Unknown artifact variant '${fileMeta.variant}'")
        return setOf(variant.platform)
    }

    override fun isVersionAvailable(config: LocalArtifactConfig, data: LocalArtifactData, version: LocalArtifactVersion): Boolean {
        return version.version in (data.variants[version.variant]?.versions?.keys ?: emptySet())
    }

    override fun isVersionAccepted(config: LocalArtifactConfig, data: LocalArtifactData, filter: LocalArtifactFilter, version: LocalArtifactVersion): Boolean {
        return version.variant == filter.variant
    }

    override fun laterVersion(config: LocalArtifactConfig, data: LocalArtifactData, version1: LocalArtifactVersion, version2: LocalArtifactVersion): LocalArtifactVersion {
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

    override fun latestInstalledVersion(
        config: LocalArtifactConfig,
        data: LocalArtifactData,
        versions: Map<LocalArtifactVersion, ArtifactFileData<LocalArtifactFileMeta>>,
        filter: LocalArtifactFilter,
    ): LocalArtifactVersion? {
        return versions.keys.filter { isVersionAccepted(config, data, filter, it) }.maxByOrNull { it.version }
    }

    override fun latestAvailableVersion(config: LocalArtifactConfig, data: LocalArtifactData, filter: LocalArtifactFilter): LocalArtifactVersion? {
        val maxVersion = data.variants[filter.variant]?.versions?.keys?.maxByOrNull { Version.parse(it, false) } ?: return null
        return LocalArtifactVersion(filter.variant, maxVersion)
    }
}
