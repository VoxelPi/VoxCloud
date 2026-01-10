package net.voxelpi.voxcloud.controller.player

import net.voxelpi.voxcloud.cloud.api.entity.CloudEntitySubscription
import net.voxelpi.voxcloud.cloud.api.player.PlayerProperties
import net.voxelpi.voxcloud.cloud.player.AbstractCloudPlayerImpl
import net.voxelpi.voxcloud.controller.ControllerContextImpl
import net.voxelpi.voxcloud.controller.api.player.ControllerCloudPlayer
import net.voxelpi.voxcloud.controller.instance.proxy.ControllerProxyImpl
import net.voxelpi.voxcloud.controller.instance.server.ControllerServerImpl

class ControllerCloudPlayerImpl(
    private val controller: ControllerContextImpl,
    override val entity: CloudEntitySubscription,
) : ControllerCloudPlayer, AbstractCloudPlayerImpl {

    override val proxy: ControllerProxyImpl
        get() = controller.instanceService.proxy()!!

    override val server: ControllerServerImpl?
        get() {
            val serverId = properties[PlayerProperties.SERVER] ?: return null
            return controller.instanceService.server(serverId)
        }
}
