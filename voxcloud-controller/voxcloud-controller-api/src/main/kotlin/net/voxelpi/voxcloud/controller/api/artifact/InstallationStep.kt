package net.voxelpi.voxcloud.controller.api.artifact

public sealed interface InstallationStep {

    public data class Process(
        val command: List<String>,
        val environment: Map<String, String>,
    ) : InstallationStep
}
