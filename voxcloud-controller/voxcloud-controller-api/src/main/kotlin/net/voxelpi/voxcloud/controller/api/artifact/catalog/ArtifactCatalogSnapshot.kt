package net.voxelpi.voxcloud.controller.api.artifact.catalog

import java.time.Instant

@JvmRecord
public data class ArtifactCatalogSnapshot<D : ArtifactCatalogState>(
    val fetched: Instant,
    val state: D,
)
