package net.voxelpi.voxcloud.controller.artifact.source.modrinth

import net.voxelpi.voxcloud.controller.api.artifact.source.ArtifactConfig

@JvmRecord
data class ModrinthArtifactConfig(
    val project: String,
    val nameTemplate: String?,
) : ArtifactConfig
