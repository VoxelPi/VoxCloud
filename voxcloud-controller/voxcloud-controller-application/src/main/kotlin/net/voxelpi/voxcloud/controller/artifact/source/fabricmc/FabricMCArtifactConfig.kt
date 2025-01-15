package net.voxelpi.voxcloud.controller.artifact.source.fabricmc

import net.voxelpi.voxcloud.controller.api.artifact.ArtifactConfig

@JvmRecord
data class FabricMCArtifactConfig(
    val loaderVersion: String,
    val installerVersion: String,
) : ArtifactConfig
