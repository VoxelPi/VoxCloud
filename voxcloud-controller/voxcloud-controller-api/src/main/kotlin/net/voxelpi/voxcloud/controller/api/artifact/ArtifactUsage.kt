package net.voxelpi.voxcloud.controller.api.artifact

public data class ArtifactUsage<V : ArtifactVersion>(
    val version: V,
    val consumer: ArtifactConsumer,
)
