package net.voxelpi.voxcloud.controller.api.artifact.source

import java.time.Instant

@JvmRecord
public data class ArtifactCatalogSnapshot<D : ArtifactCatalog>(
    val fetched: Instant,
    val state: D,
)
