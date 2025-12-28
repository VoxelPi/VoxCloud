package net.voxelpi.voxcloud.controller.artifact.source.fabric

import com.google.gson.reflect.TypeToken
import net.voxelpi.mclib.api.util.gsonTypeTokenOf
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.controller.api.artifact.ArtifactDefinition
import net.voxelpi.voxcloud.controller.api.artifact.ArtifactTag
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

object FabricArtifactSource : ArtifactSource<FabricArtifactConfig, FabricArtifactData, FabricArtifactFilter, FabricArtifactFileMeta, FabricArtifactVersion>(FabricArtifactSource.ID) {

    const val ID = "fabric"

    override val definitionTypeToken: TypeToken<ArtifactDefinition<FabricArtifactConfig>> = gsonTypeTokenOf()
    override val dataSnapshotTypeToken: TypeToken<ArtifactDataSnapshot<FabricArtifactData>> = gsonTypeTokenOf()
    override val tagsTypeToken: TypeToken<Map<String, ArtifactTag<FabricArtifactFilter, FabricArtifactVersion>>> = gsonTypeTokenOf()
    override val fileDataTypeToken: TypeToken<ArtifactFileData<FabricArtifactFileMeta>> = gsonTypeTokenOf()
    override val fileMetaTypeToken: TypeToken<FabricArtifactFileMeta> = gsonTypeTokenOf()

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
}
