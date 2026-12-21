package net.voxelpi.voxcloud.controller.artifact.source.local

import net.voxelpi.voxcloud.controller.api.artifact.repository.ArtifactInstallationMeta
import java.nio.file.Path

@JvmRecord
data class LocalArtifactInstallationMeta(
    val variant: String,
    val version: String,
    val sourcePath: Path,
) : ArtifactInstallationMeta<LocalArtifactVersion> {

    override fun artifactFileVersion(): LocalArtifactVersion {
        return LocalArtifactVersion(variant, version)
    }
}
