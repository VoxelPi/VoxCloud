package net.voxelpi.voxcloud.controller.artifact.source.fill

import net.voxelpi.voxcloud.controller.api.artifact.source.ArtifactFileMeta
import net.voxelpi.voxcloud.controller.util.FIllDownloadsAPI

@JvmRecord
data class FillArtifactFileMeta(
    val version: FIllDownloadsAPI.ProjectVersion,
    val build: FIllDownloadsAPI.ProjectVersionBuild,
    val download: FIllDownloadsAPI.ProjectVersionBuild.Download,
) : ArtifactFileMeta<FillArtifactVersion> {

    override fun artifactFileVersion(): FillArtifactVersion {
        return FillArtifactVersion(version.id, build.id, download.name)
    }
}
