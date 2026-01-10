package net.voxelpi.voxcloud.server.fabric.api.player

import net.voxelpi.voxcloud.server.api.player.ServerPlayer
import net.voxelpi.voxcloud.server.fabric.api.FabricServerContext

public interface FabricServerPlayer : ServerPlayer {

    public val minecraftPlayer: net.minecraft.server.level.ServerPlayer

    override val server: FabricServerContext
}
