package net.voxelpi.voxcloud.controller.api.artifact

import net.voxelpi.voxcloud.controller.api.artifact.source.ArtifactFilter
import net.voxelpi.voxcloud.controller.api.artifact.source.ArtifactVersion

@JvmRecord
public data class ArtifactTag<out F : ArtifactFilter, out V : ArtifactVersion>(
    public val filter: F,
    public val version: V,
)
