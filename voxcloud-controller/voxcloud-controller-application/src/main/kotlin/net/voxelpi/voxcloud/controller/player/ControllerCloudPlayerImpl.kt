package net.voxelpi.voxcloud.controller.player

import net.voxelpi.voxcloud.cloud.api.entity.CloudEntitySubscription
import net.voxelpi.voxcloud.cloud.api.player.PlayerProperties
import net.voxelpi.voxcloud.cloud.player.CloudPlayerImpl
import net.voxelpi.voxcloud.controller.ControllerImpl
import net.voxelpi.voxcloud.controller.api.player.ControllerCloudPlayer
import net.voxelpi.voxcloud.controller.instance.proxy.ControllerProxyImpl
import net.voxelpi.voxcloud.controller.instance.server.ControllerServerImpl

class ControllerCloudPlayerImpl(
    override val entity: CloudEntitySubscription,
) : ControllerCloudPlayer, CloudPlayerImpl {

    override val proxy: ControllerProxyImpl
        get() = ControllerImpl.instanceService.proxy()!!

    override val server: ControllerServerImpl?
        get() {
            val serverId = properties[PlayerProperties.SERVER] ?: return null
            return ControllerImpl.instanceService.server(serverId)
        }
}
