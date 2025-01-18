package net.voxelpi.voxcloud.controller.instance.server

import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.controller.CloudControllerImpl
import net.voxelpi.voxcloud.controller.api.instance.server.ControllerServer
import net.voxelpi.voxcloud.controller.api.instance.server.ControllerServerConfig
import net.voxelpi.voxcloud.controller.instance.ControllerInstanceImpl
import java.nio.file.Path

class ControllerServerImpl(
    controller: CloudControllerImpl,
    override val config: ControllerServerConfig,
    directory: Path,
    port: Int,
) : ControllerInstanceImpl(controller, config, directory, port), ControllerServer {

    override val platform: InstancePlatform.Server = config.platform
}
