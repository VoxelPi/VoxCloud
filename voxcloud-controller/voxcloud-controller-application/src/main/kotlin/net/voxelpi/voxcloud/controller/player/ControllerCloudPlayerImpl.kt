package net.voxelpi.voxcloud.controller.player

import net.voxelpi.event.EventScope
import net.voxelpi.event.EventScopeProvider
import net.voxelpi.event.on
import net.voxelpi.event.post
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntitySubscription
import net.voxelpi.voxcloud.cloud.api.entity.event.CloudEntityStateEvents
import net.voxelpi.voxcloud.cloud.api.player.PlayerProperties
import net.voxelpi.voxcloud.cloud.player.AbstractCloudPlayerImpl
import net.voxelpi.voxcloud.controller.ControllerContextImpl
import net.voxelpi.voxcloud.controller.api.event.player.PlayerPropertyMapUpdateEvent
import net.voxelpi.voxcloud.controller.api.event.player.PlayerTagSetUpdateEvent
import net.voxelpi.voxcloud.controller.api.player.ControllerCloudPlayer
import net.voxelpi.voxcloud.controller.instance.proxy.ControllerProxyImpl
import net.voxelpi.voxcloud.controller.instance.server.ControllerServerImpl

class ControllerCloudPlayerImpl(
    private val controller: ControllerContextImpl,
    override val entity: CloudEntitySubscription,
    override val eventScope: EventScope,
) : ControllerCloudPlayer, AbstractCloudPlayerImpl, EventScopeProvider {

    override val proxy: ControllerProxyImpl
        get() = controller.instanceService.proxy()!!

    override val server: ControllerServerImpl?
        get() {
            val serverId = properties[PlayerProperties.SERVER] ?: return null
            return controller.instanceService.server(serverId)
        }

    init {
        entity.on<CloudEntityStateEvents.PropertyMapUpdate> { (val before, val after) ->
            eventScope.post(PlayerPropertyMapUpdateEvent(this, before, after))
        }
        entity.on<CloudEntityStateEvents.TagSetUpdate> { (val before, val after) ->
            eventScope.post(PlayerTagSetUpdateEvent(this, before, after))
        }
    }
}
