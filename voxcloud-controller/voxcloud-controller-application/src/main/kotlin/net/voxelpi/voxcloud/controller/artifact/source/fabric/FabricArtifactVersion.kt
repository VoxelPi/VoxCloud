package net.voxelpi.voxcloud.controller.artifact.source.fabric

import net.voxelpi.voxcloud.controller.api.artifact.source.ArtifactVersion

@JvmRecord
data class FabricArtifactVersion(
    val gameVersion: String,
    val loaderVersion: String,
    val installerVersion: String,
) : ArtifactVersion {

    override fun toString(): String {
        return "$gameVersion/$loaderVersion/$installerVersion"
    }
}
