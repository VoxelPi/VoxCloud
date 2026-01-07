package net.voxelpi.voxcloud.server.paper.api

import net.voxelpi.voxcloud.server.api.ServerContext
import net.voxelpi.voxcloud.server.paper.api.player.PaperServerCloudPlayerService
import org.bukkit.Server

public interface PaperServerContext : ServerContext {

    override val playerService: PaperServerCloudPlayerService

    public val minecraftServer: Server
}
