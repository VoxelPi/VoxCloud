package net.voxelpi.voxcloud.controller.artifact.source.fill

import net.voxelpi.voxcloud.controller.api.artifact.ArtifactVersion

@JvmRecord
data class FillArtifactVersion(
    val version: String,
    val build: Int,
    val download: String,
) : ArtifactVersion {

    override fun toString(): String {
        return "$version/$build/$download"
    }
}
