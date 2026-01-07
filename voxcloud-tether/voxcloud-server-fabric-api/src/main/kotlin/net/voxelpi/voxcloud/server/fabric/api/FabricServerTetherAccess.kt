package net.voxelpi.voxcloud.server.fabric.api

import net.voxelpi.voxcloud.server.api.ServerTetherAccess

public interface FabricServerTetherAccess : ServerTetherAccess {

    override val server: FabricServerContext
}
