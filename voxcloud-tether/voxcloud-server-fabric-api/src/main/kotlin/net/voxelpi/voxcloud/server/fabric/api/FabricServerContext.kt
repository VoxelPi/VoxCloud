package net.voxelpi.voxcloud.server.fabric.api

import net.voxelpi.voxcloud.server.api.ServerContext
import net.voxelpi.voxcloud.server.fabric.api.player.FabricServerPlayerService

public interface FabricServerContext : ServerContext {

    override val playerService: FabricServerPlayerService<*>
}
