package net.voxelpi.voxcloud.controller.artifact.source.fill

import net.voxelpi.voxcloud.controller.api.artifact.source.ArtifactFilter

@JvmRecord
data class FillArtifactFilter(
    val gameVersion: String,
) : ArtifactFilter
