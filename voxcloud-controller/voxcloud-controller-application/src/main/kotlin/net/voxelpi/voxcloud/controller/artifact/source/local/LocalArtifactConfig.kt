package net.voxelpi.voxcloud.controller.artifact.source.local

import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.controller.api.artifact.source.ArtifactConfig
import java.nio.file.Path

@JvmRecord
data class LocalArtifactConfig(
    val variants: Map<String, Variant>,
) : ArtifactConfig {

    @JvmRecord
    data class Variant(
        val platform: InstancePlatform,
        val path: Path,
        val namePattern: String,
        val nameTemplate: String?,
    )
}
