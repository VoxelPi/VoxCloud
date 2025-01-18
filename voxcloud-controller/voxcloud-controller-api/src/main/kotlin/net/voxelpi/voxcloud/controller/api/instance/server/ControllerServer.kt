package net.voxelpi.voxcloud.controller.api.instance.server

import net.voxelpi.voxcloud.cloud.api.instance.server.CloudServer
import net.voxelpi.voxcloud.controller.api.instance.ControllerInstance

public interface ControllerServer : CloudServer, ControllerInstance {

    override val config: ControllerServerConfig
}
