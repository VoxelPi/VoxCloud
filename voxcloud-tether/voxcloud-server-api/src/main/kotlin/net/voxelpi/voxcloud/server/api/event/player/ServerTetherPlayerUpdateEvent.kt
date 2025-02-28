package net.voxelpi.voxcloud.server.api.event.player

import net.voxelpi.voxcloud.server.api.event.ServerTetherEvent
import net.voxelpi.voxcloud.server.api.player.ServerPlayer

@JvmRecord
public data class ServerTetherPlayerUpdateEvent(
    val player: ServerPlayer,
) : ServerTetherEvent
