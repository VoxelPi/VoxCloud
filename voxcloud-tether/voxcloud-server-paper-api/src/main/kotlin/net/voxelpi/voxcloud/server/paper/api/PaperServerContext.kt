package net.voxelpi.voxcloud.server.paper.api

import net.voxelpi.voxcloud.server.api.ServerContext
import net.voxelpi.voxcloud.server.paper.api.player.PaperServerPlayerService
import org.bukkit.Server

public interface PaperServerContext : ServerContext {

    override val playerService: PaperServerPlayerService<*>

    public val minecraftServer: Server
}
