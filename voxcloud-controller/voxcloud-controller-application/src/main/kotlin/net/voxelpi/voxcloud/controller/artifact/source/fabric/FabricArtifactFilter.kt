package net.voxelpi.voxcloud.controller.artifact.source.fabric

import net.voxelpi.voxcloud.controller.api.artifact.ArtifactFilter

@JvmRecord
data class FabricArtifactFilter(
    val gameVersion: String,
    val useRecommendedLoader: Boolean,
    val useRecommendedInstaller: Boolean,
) : ArtifactFilter
