package net.voxelpi.voxcloud.server.paper

import net.voxelpi.voxcloud.server.PlatformServerImpl
import net.voxelpi.voxcloud.server.paper.api.PaperPlatformServer
import org.bukkit.Server

class PaperPlatformServerImpl(
    private val server: Server,
) : PlatformServerImpl(), PaperPlatformServer {

    override val port: Int
        get() = server.port
}
