package net.voxelpi.voxcloud.controller.artifact.source.local

import net.voxelpi.voxcloud.controller.api.artifact.catalog.ArtifactCatalogState
import java.nio.file.Path

@JvmRecord
data class LocalArtifactCatalogState(
    val variants: Map<String, Variant>,
) : ArtifactCatalogState {

    @JvmRecord
    data class Variant(
        val id: String,
        val versions: Map<String, Version>,
    )

    @JvmRecord
    data class Version(
        val version: String,
        val path: Path,
        val sha256: String,
    )
}
