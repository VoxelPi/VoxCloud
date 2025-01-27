package net.voxelpi.voxcloud.controller.api.instance

import net.voxelpi.voxcloud.cloud.api.instance.CloudInstance
import net.voxelpi.voxcloud.cloud.api.storage.property.MutablePropertyMap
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
     * The properties of the instance.
     */
    public val properties: MutablePropertyMap
}
