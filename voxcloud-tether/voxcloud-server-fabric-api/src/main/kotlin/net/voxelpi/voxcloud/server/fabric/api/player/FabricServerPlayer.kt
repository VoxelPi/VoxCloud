package net.voxelpi.voxcloud.server.fabric.api.player

import net.voxelpi.voxcloud.server.api.player.ServerPlayer

public interface FabricServerPlayer : ServerPlayer {

    public val platformPlayer: net.minecraft.server.level.ServerPlayer
}
