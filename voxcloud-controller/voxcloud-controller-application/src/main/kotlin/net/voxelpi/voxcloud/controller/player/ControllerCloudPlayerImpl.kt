package net.voxelpi.voxcloud.controller.player

import net.voxelpi.voxcloud.cloud.api.player.PlayerProperties
import net.voxelpi.voxcloud.cloud.api.storage.property.MonitoredPropertyMap
import net.voxelpi.voxcloud.cloud.api.storage.tag.MonitoredTagSet
import net.voxelpi.voxcloud.cloud.player.CloudPlayerImpl
import net.voxelpi.voxcloud.controller.ControllerImpl
import net.voxelpi.voxcloud.controller.api.player.ControllerCloudPlayer
import net.voxelpi.voxcloud.controller.instance.proxy.ControllerProxyImpl
import net.voxelpi.voxcloud.controller.instance.server.ControllerServerImpl
import java.util.UUID

class ControllerCloudPlayerImpl(
    override val uniqueId: UUID,
    override val username: String,
    override val properties: MonitoredPropertyMap,
    override val tags: MonitoredTagSet,
) : ControllerCloudPlayer, CloudPlayerImpl {

    override val proxy: ControllerProxyImpl
        get() = ControllerImpl.instanceService.proxy()!!

    override val server: ControllerServerImpl?
        get() {
            val serverId = properties[PlayerProperties.SERVER] ?: return null
            return ControllerImpl.instanceService.server(serverId)
        }

    internal fun cleanup() {
        properties.cleanup()
        tags.cleanup()
    }
}
