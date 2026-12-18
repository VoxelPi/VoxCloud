package net.voxelpi.voxcloud.controller.artifact.source.fabric

import net.voxelpi.voxcloud.controller.api.artifact.source.ArtifactCatalog

@JvmRecord
data class FabricArtifactCatalog(
    val gameVersions: List<String>,
    val loaderVersions: List<String>,
    val installerVersions: List<String>,
    val recommendedLoaderVersion: String,
    val recommendedInstallerVersion: String,
) : ArtifactCatalog
