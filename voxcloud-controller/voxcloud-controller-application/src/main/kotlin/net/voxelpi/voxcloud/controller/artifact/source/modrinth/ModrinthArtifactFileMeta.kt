package net.voxelpi.voxcloud.controller.artifact.source.modrinth

import net.voxelpi.voxcloud.controller.api.artifact.source.ArtifactFileMeta
import net.voxelpi.voxcloud.controller.util.ModrinthAPI

@JvmRecord
data class ModrinthArtifactFileMeta(
    val version: ModrinthAPI.VersionInfo,
    val file: ModrinthAPI.VersionInfo.File,
) : ArtifactFileMeta<ModrinthArtifactVersion> {

    override fun artifactFileVersion(): ModrinthArtifactVersion {
        return ModrinthArtifactVersion(version.id, file.filename)
    }
}
