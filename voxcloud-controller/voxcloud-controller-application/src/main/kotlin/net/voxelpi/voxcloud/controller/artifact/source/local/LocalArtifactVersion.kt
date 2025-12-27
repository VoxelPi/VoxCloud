package net.voxelpi.voxcloud.controller.artifact.source.local

import net.voxelpi.voxcloud.controller.api.artifact.source.ArtifactVersion

@JvmRecord
data class LocalArtifactVersion(
    val variant: String,
    val version: String,
) : ArtifactVersion {

    override fun toString(): String {
        return "$variant/$version"
    }
}
