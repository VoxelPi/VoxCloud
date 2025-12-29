package net.voxelpi.voxcloud.controller.artifact.source.local

import net.voxelpi.voxcloud.controller.api.artifact.source.ArtifactFileMeta
import java.nio.file.Path

@JvmRecord
data class LocalArtifactFileMeta(
    val variant: String,
    val version: String,
    val sourcePath: Path,
) : ArtifactFileMeta<LocalArtifactVersion> {

    override fun artifactFileVersion(): LocalArtifactVersion {
        return LocalArtifactVersion(variant, version)
    }
}
