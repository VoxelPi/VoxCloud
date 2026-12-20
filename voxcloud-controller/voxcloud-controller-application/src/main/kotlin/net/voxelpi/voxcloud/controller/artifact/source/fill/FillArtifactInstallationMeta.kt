package net.voxelpi.voxcloud.controller.artifact.source.fill

import net.voxelpi.voxcloud.controller.api.artifact.repository.ArtifactInstallationMeta
import net.voxelpi.voxcloud.controller.util.FIllDownloadsAPI

@JvmRecord
data class FillArtifactInstallationMeta(
    val version: FIllDownloadsAPI.ProjectVersion,
    val build: FIllDownloadsAPI.ProjectVersionBuild,
    val download: String,
) : ArtifactInstallationMeta<FillArtifactVersion> {

    override fun artifactFileVersion(): FillArtifactVersion {
        return FillArtifactVersion(version.id, build.id, download)
    }
}
