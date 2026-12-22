package net.voxelpi.voxcloud.controller.artifact.source.fill

import net.voxelpi.voxcloud.controller.api.artifact.ArtifactConfig

@JvmRecord
data class FillArtifactConfig(
    val project: String,
    val defaultDownload: String,
    val nameTemplate: String?,
    val perBuildFolders: Boolean,
    val jvmOptionsPreset: String?,
) : ArtifactConfig
