package net.voxelpi.voxcloud.server.fabric.player

import kotlinx.coroutines.launch
import net.kyori.adventure.audience.Audience
import net.kyori.adventure.audience.ForwardingAudience
import net.minecraft.server.level.ServerPlayer
import net.voxelpi.event.on
import net.voxelpi.event.post
import net.voxelpi.voxcloud.cloud.api.entity.event.CloudEntityUpdateEvent
import net.voxelpi.voxcloud.cloud.api.entity.monitor.CloudEntitySubscription
import net.voxelpi.voxcloud.server.api.event.player.ServerTetherPlayerUpdateEvent
import net.voxelpi.voxcloud.server.fabric.FabricServerTetherImpl
import net.voxelpi.voxcloud.server.fabric.api.player.FabricServerPlayer
import net.voxelpi.voxcloud.server.player.ServerPlayerImpl
import java.util.UUID

class FabricServerPlayerImpl(
    private val tether: FabricServerTetherImpl,
    override val platformPlayer: ServerPlayer,
    override val entity: CloudEntitySubscription,
) : FabricServerPlayer, ServerPlayerImpl, ForwardingAudience.Single {

    override val uniqueId: UUID
        get() = platformPlayer.uuid

    override val name: String
        get() = platformPlayer.gameProfile.name

    override fun audience(): Audience {
        return platformPlayer
    }

    init {
        entity.on<CloudEntityUpdateEvent> {
            tether.coroutineScope.launch { tether.eventScope.post(ServerTetherPlayerUpdateEvent(this@FabricServerPlayerImpl)) }
        }
    }

    fun cleanup() {
        entity.close()
    }
}
