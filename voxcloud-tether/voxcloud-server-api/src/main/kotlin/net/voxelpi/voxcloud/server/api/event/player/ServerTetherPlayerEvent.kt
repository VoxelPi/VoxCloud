package net.voxelpi.voxcloud.server.api.event.player

import net.voxelpi.voxcloud.server.api.event.ServerTetherEvent
import net.voxelpi.voxcloud.server.api.player.ServerPlayer

public interface ServerTetherPlayerEvent : ServerTetherEvent {

    public val player: ServerPlayer
}
