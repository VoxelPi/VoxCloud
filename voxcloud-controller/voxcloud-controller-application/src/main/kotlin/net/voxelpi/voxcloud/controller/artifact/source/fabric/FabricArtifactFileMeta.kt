package net.voxelpi.voxcloud.controller.artifact.source.fabric

import net.voxelpi.voxcloud.controller.api.artifact.source.ArtifactFileMeta

@JvmRecord
data class FabricArtifactFileMeta(
    val gameVersion: String,
    val loaderVersion: String,
    val installerVersion: String,
) : ArtifactFileMeta<FabricArtifactVersion> {

    override fun artifactFileVersion(): FabricArtifactVersion {
        return FabricArtifactVersion(gameVersion, loaderVersion, installerVersion)
    }
}
