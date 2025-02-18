package net.voxelpi.voxcloud.server.fabric.api.player

import net.minecraft.server.network.ServerPlayerEntity
import net.voxelpi.voxcloud.server.api.player.ServerTetherPlayer

public interface FabricTetherPlayer : ServerTetherPlayer {

    public val platformPlayer: ServerPlayerEntity
}
