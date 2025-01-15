package net.voxelpi.voxcloud.controller.artifact.source.papermc

import net.voxelpi.voxcloud.controller.api.artifact.ArtifactConfig

@JvmRecord
data class PaperMCArtifactConfig(
    val project: String,
) : ArtifactConfig
