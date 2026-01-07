package net.voxelpi.voxcloud.server.paper.api

import net.voxelpi.voxcloud.server.api.ServerTetherAccess

public interface PaperServerTetherAccess : ServerTetherAccess {

    override val server: PaperServerContext
}
