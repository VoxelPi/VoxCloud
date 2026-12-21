package net.voxelpi.voxcloud.controller.artifact.source.fill

import net.voxelpi.voxcloud.controller.api.artifact.ArtifactFilter
import net.voxelpi.voxcloud.controller.util.FIllDownloadsAPI

@JvmRecord
data class FillArtifactFilter(
    val version: String,
    val download: String,
    val channel: FIllDownloadsAPI.Channel,
) : ArtifactFilter
