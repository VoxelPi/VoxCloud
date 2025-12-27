package net.voxelpi.voxcloud.controller.artifact.source.fabric

import net.voxelpi.voxcloud.controller.api.artifact.source.ArtifactData

@JvmRecord
data class FabricArtifactData(
    val gameVersions: List<String>,
    val loaderVersions: List<String>,
    val installerVersions: List<String>,
    val recommendedLoaderVersion: String,
    val recommendedInstallerVersion: String,
) : ArtifactData
