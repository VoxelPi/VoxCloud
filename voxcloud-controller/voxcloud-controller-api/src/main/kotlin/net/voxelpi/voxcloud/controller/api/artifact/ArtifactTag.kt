package net.voxelpi.voxcloud.controller.api.artifact

@JvmRecord
public data class ArtifactTag<out F : ArtifactFilter, out V : ArtifactVersion>(
    public val filter: F,
    public val version: V,
)
