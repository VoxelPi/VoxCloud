package net.voxelpi.voxcloud.controller.api.instance

import net.voxelpi.voxcloud.cloud.api.instance.CloudInstance
import net.voxelpi.voxcloud.controller.api.artifact.ArtifactDeployment
import java.nio.file.Path

public interface ControllerInstance : CloudInstance {

    /**
     * The config of the instance.
     */
    public val config: ControllerInstanceConfig

    /**
     * The directory of the instance.
     */
    public val directory: Path

    /**
     * The port of the instance.
     */
    public val port: Int

    /**
     * The installed application artifact.
     */
    public val installedApplication: ArtifactDeployment?

    /**
     * The installed addon artifacts.
     */
    public val installedAddons: List<ArtifactDeployment>

    /**
     * The deployment options of this instance.
     */
    public val deploymentOptions: InstanceDeploymentOptions
}
