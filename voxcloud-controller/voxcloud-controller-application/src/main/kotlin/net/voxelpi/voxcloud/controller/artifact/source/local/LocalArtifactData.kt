package net.voxelpi.voxcloud.controller.artifact.source.local

import net.voxelpi.voxcloud.controller.api.artifact.source.ArtifactData
import java.nio.file.Path

@JvmRecord
data class LocalArtifactData(
    val variants: Map<String, Variant>,
) : ArtifactData {

    @JvmRecord
    data class Variant(
        val id: String,
        val versions: Map<String, Version>,
    )

    @JvmRecord
    data class Version(
        val version: String,
        val path: Path,
        val hashSha256: String,
    )
}
