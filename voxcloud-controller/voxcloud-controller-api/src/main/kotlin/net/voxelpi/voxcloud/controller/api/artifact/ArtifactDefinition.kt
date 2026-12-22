package net.voxelpi.voxcloud.controller.api.artifact

@JvmRecord
public data class ArtifactDefinition<C : ArtifactConfig>(
    val id: String,
    val source: String,
    val config: C,
    val installationSteps: List<InstallationStep>,
    val deployment: ArtifactDeploymentOptions,
)
