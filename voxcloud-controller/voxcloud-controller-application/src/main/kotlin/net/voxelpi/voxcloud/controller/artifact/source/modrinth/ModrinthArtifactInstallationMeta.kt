package net.voxelpi.voxcloud.controller.artifact.source.modrinth

import net.voxelpi.voxcloud.controller.api.artifact.repository.ArtifactInstallationMeta
import net.voxelpi.voxcloud.controller.util.ModrinthAPI

@JvmRecord
data class ModrinthArtifactInstallationMeta(
    val versionInfo: ModrinthAPI.VersionInfo,
) : ArtifactInstallationMeta<ModrinthArtifactVersion> {

    override fun artifactFileVersion(): ModrinthArtifactVersion {
        return ModrinthArtifactVersion(versionInfo.versionNumber, versionInfo.id)
    }
}
