package net.voxelpi.voxcloud.controller.api.artifact.source

import java.time.Instant

@JvmRecord
public data class ArtifactDataSnapshot<D : ArtifactData>(
    val fetched: Instant,
    val data: D,
)
