package net.voxelpi.voxcloud.server.fabric.player

import kotlinx.coroutines.launch
import net.kyori.adventure.audience.Audience
import net.kyori.adventure.audience.ForwardingAudience
import net.minecraft.server.level.ServerPlayer
import net.voxelpi.event.on
import net.voxelpi.event.post
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntitySubscription
import net.voxelpi.voxcloud.cloud.api.entity.event.CloudEntityStateEvents
import net.voxelpi.voxcloud.server.api.event.player.ServerTetherPlayerUpdateEvent
import net.voxelpi.voxcloud.server.fabric.FabricServerContextImpl
import net.voxelpi.voxcloud.server.fabric.FabricServerTetherImpl
import net.voxelpi.voxcloud.server.fabric.api.player.FabricServerPlayer
import net.voxelpi.voxcloud.server.player.AbstractServerPlayerImpl
import java.util.UUID

class FabricServerPlayerImpl(
    private val tether: FabricServerTetherImpl,
    override val minecraftPlayer: ServerPlayer,
    override val entity: CloudEntitySubscription,
) : FabricServerPlayer, AbstractServerPlayerImpl, ForwardingAudience.Single {

    override val uniqueId: UUID
        get() = minecraftPlayer.uuid

    override val name: String
        get() = minecraftPlayer.gameProfile.name

    override val server: FabricServerContextImpl
        get() = tether.server

    override fun audience(): Audience {
        return minecraftPlayer
    }

    init {
        entity.on<CloudEntityStateEvents> {
            tether.coroutineScope.launch { tether.eventScope.post(ServerTetherPlayerUpdateEvent(this@FabricServerPlayerImpl)) }
        }
    }

    fun cleanup() {
        entity.close()
    }
}
