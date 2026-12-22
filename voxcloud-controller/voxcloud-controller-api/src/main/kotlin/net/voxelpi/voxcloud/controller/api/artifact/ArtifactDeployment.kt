package net.voxelpi.voxcloud.controller.api.artifact

import java.nio.file.Path

@JvmRecord
public data class ArtifactDeployment(
    val artifact: String,
    val tag: String,
    val version: ArtifactVersion,
    val path: Path,
    val options: ArtifactDeploymentOptions,
)
