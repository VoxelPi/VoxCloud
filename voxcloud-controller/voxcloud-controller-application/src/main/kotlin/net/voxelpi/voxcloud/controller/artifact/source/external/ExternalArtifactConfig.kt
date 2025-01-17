package net.voxelpi.voxcloud.controller.artifact.source.external

import net.voxelpi.voxcloud.controller.api.artifact.ArtifactConfig

@JvmRecord
data class ExternalArtifactConfig(
    val namePattern: String,
) : ArtifactConfig
