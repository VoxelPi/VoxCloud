package net.voxelpi.voxcloud.controller.api.artifact

import net.voxelpi.voxcloud.controller.api.artifact.source.ArtifactConfig

@JvmRecord
public data class ArtifactDefinition<C : ArtifactConfig>(
    val id: String,
    val source: String,
    val config: C,
)
