package net.voxelpi.voxcloud.server.paper

import net.voxelpi.voxcloud.cloud.api.instance.server.CloudServer
import net.voxelpi.voxcloud.server.ServerTetherImpl
import net.voxelpi.voxcloud.server.paper.api.PaperServerTether
import net.voxelpi.voxcloud.server.paper.api.player.PaperPlayerService

class PaperServerTetherImpl : ServerTetherImpl(), PaperServerTether {

    override val instance: CloudServer
        get() = TODO("Not yet implemented")

    override val instancePlayerService: PaperPlayerService
        get() = TODO("Not yet implemented")
}
