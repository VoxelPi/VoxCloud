package net.voxelpi.voxcloud.controller.api.instance

public data class InstanceDeploymentOptions(
    val jvmArguments: List<String>,
    val environment: Map<String, String>,
)
