package net.voxelpi.voxcloud.controller.artifact.source.local

import net.voxelpi.voxcloud.controller.api.artifact.ArtifactFilter

@JvmRecord
data class LocalArtifactFilter(
    val variant: String,
) : ArtifactFilter
