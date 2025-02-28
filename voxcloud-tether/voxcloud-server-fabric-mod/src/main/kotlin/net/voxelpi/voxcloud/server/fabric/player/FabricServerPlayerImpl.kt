package net.voxelpi.voxcloud.server.fabric.player

import kotlinx.coroutines.launch
import net.kyori.adventure.audience.Audience
import net.kyori.adventure.audience.ForwardingAudience
import net.minecraft.server.network.ServerPlayerEntity
import net.voxelpi.event.post
import net.voxelpi.voxcloud.cloud.api.instance.proxy.CloudProxy
import net.voxelpi.voxcloud.cloud.api.instance.server.CloudServer
import net.voxelpi.voxcloud.cloud.api.storage.property.MonitoredPropertyMap
import net.voxelpi.voxcloud.cloud.api.storage.tag.MonitoredTagSet
import net.voxelpi.voxcloud.server.api.event.player.ServerTetherPlayerUpdateEvent
import net.voxelpi.voxcloud.server.fabric.FabricServerTetherImpl
import net.voxelpi.voxcloud.server.fabric.api.player.FabricServerPlayer
import net.voxelpi.voxcloud.server.player.ServerPlayerImpl
import java.util.UUID

class FabricServerPlayerImpl(
    private val tether: FabricServerTetherImpl,
    override val platformPlayer: ServerPlayerEntity,
    override val properties: MonitoredPropertyMap,
    override val tags: MonitoredTagSet,
) : FabricServerPlayer, ServerPlayerImpl, ForwardingAudience.Single {

    override val uniqueId: UUID
        get() = platformPlayer.uuid

    override val username: String
        get() = platformPlayer.gameProfile.name

    override val proxy: CloudProxy
        get() = TODO("Not yet implemented")

    override val server: CloudServer?
        get() = tether.instance

    override fun audience(): Audience {
        return platformPlayer
    }

    init {
        properties.onUpdate = {
            tether.coroutineScope.launch { tether.eventScope.post(ServerTetherPlayerUpdateEvent(this@FabricServerPlayerImpl)) }
        }
        tags.onUpdate = {
            tether.coroutineScope.launch { tether.eventScope.post(ServerTetherPlayerUpdateEvent(this@FabricServerPlayerImpl)) }
        }
    }

    fun cleanup() {
        properties.cleanup()
        tags.cleanup()
    }
}
