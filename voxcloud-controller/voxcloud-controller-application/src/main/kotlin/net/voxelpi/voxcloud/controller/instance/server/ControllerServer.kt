package net.voxelpi.voxcloud.controller.instance.server

import net.voxelpi.voxcloud.cloud.api.NetworkId
import net.voxelpi.voxcloud.cloud.api.instance.server.CloudServer
import net.voxelpi.voxcloud.controller.CloudControllerImpl
import net.voxelpi.voxcloud.controller.instance.ControllerInstance
import java.nio.file.Path
import java.util.UUID

class ControllerServer(
    cloud: CloudControllerImpl,
    override val config: ControllerServerConfig,
    template: ControllerServerTemplate,
    index: Int,
    directory: Path,
    port: Int,
) : ControllerInstance(cloud, NetworkId.Indexed(UUID.randomUUID(), template.id, index), template, directory), CloudServer {

    override val name: String
        get() = serviceId.name

    override fun applicationPath(): Path {
        return directory.resolve("paper.jar") // TODO: Hardcoded for now.
    }
}
