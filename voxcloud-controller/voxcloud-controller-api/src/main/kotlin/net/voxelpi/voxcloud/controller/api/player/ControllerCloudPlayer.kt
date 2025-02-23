package net.voxelpi.voxcloud.controller.api.player

import net.voxelpi.voxcloud.cloud.api.player.CloudPlayer
import net.voxelpi.voxcloud.controller.api.instance.proxy.ControllerProxy
import net.voxelpi.voxcloud.controller.api.instance.server.ControllerServer

public interface ControllerCloudPlayer : CloudPlayer {

    override val proxy: ControllerProxy

    override val server: ControllerServer?
}
