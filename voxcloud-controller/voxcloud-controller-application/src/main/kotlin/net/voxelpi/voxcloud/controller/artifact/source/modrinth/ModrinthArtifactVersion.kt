package net.voxelpi.voxcloud.controller.artifact.source.modrinth

import net.voxelpi.voxcloud.controller.api.artifact.source.ArtifactVersion

@JvmRecord
data class ModrinthArtifactVersion(
    val versionNumber: String,
    val version: String,
) : ArtifactVersion {

    override fun toString(): String {
        return "$versionNumber/$version"
    }
}
