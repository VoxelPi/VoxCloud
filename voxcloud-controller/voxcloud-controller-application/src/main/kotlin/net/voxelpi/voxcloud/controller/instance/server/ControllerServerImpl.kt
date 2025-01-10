package net.voxelpi.voxcloud.controller.instance.server

import net.voxelpi.voxcloud.controller.CloudControllerImpl
import net.voxelpi.voxcloud.controller.api.instance.server.ControllerServer
import net.voxelpi.voxcloud.controller.instance.ControllerInstanceImpl
import java.nio.file.Path

class ControllerServerImpl(
    cloud: CloudControllerImpl,
    override val config: ControllerServerConfig,
    template: ControllerServerTemplate,
    directory: Path,
) : ControllerInstanceImpl(cloud, config.id, template, directory), ControllerServer {

    override val port: Int
        get() = config.port

    override fun applicationPath(): Path {
        return when (config.platform) {
            ControllerServerPlatform.Fabric -> directory.resolve("fabric-server.jar")
            ControllerServerPlatform.Paper -> directory.resolve("paper.jar")
        }
    }
}
