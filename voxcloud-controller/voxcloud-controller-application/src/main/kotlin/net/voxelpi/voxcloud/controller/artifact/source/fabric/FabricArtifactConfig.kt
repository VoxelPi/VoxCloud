package net.voxelpi.voxcloud.controller.artifact.source.fabric

import net.voxelpi.voxcloud.controller.api.artifact.ArtifactConfig

@JvmRecord
data class FabricArtifactConfig(
    val nameTemplate: String?,
) : ArtifactConfig
