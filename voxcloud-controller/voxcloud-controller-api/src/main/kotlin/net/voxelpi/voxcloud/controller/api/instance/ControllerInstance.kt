package net.voxelpi.voxcloud.controller.api.instance

import net.voxelpi.voxcloud.cloud.api.instance.CloudInstance
import java.nio.file.Path

public interface ControllerInstance : CloudInstance {

    /**
     * The directory of this instance.
     */
    public val directory: Path
}
