package net.voxelpi.voxcloud.controller.artifact.source.modrinth

import net.voxelpi.voxcloud.controller.api.artifact.ArtifactVersion

@JvmRecord
data class ModrinthArtifactVersion(
    val versionNumber: String,
    val id: String,
) : ArtifactVersion {

    override fun toString(): String {
        return "$versionNumber/$id"
    }
}
