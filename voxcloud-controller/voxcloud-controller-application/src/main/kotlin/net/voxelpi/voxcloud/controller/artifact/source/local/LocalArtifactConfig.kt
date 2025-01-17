package net.voxelpi.voxcloud.controller.artifact.source.local

import net.voxelpi.voxcloud.controller.api.artifact.ArtifactConfig

@JvmRecord
data class LocalArtifactConfig(
    val source: String,
    val namePattern: String,
) : ArtifactConfig
