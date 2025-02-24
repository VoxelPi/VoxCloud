package net.voxelpi.voxcloud.server.fabric.api.player

import net.minecraft.server.network.ServerPlayerEntity
import net.voxelpi.voxcloud.server.api.player.ServerPlayer

public interface FabricServerPlayer : ServerPlayer {

    public val platformPlayer: ServerPlayerEntity
}
