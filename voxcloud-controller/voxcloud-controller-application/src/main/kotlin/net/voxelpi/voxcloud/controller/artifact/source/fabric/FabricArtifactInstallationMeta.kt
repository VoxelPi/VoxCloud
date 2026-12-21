package net.voxelpi.voxcloud.controller.artifact.source.fabric

import net.voxelpi.voxcloud.controller.api.artifact.repository.ArtifactInstallationMeta

@JvmRecord
data class FabricArtifactInstallationMeta(
    val gameVersion: String,
    val loaderVersion: String,
    val installerVersion: String,
) : ArtifactInstallationMeta<FabricArtifactVersion> {

    override fun artifactFileVersion(): FabricArtifactVersion {
        return FabricArtifactVersion(gameVersion, loaderVersion, installerVersion)
    }
}
