package net.voxelpi.voxcloud.controller.api.artifact

public data class ArtifactDeploymentOptions(
    val jvmArguments: List<String>,
    val environment: Map<String, String>,
)
