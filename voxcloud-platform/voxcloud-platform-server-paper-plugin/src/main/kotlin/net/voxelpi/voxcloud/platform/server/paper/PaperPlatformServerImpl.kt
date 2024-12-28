package net.voxelpi.voxcloud.platform.server.paper

import net.voxelpi.voxcloud.platform.server.PlatformServerImpl
import net.voxelpi.voxcloud.platform.server.paper.api.PaperPlatformServer
import org.bukkit.Server

class PaperPlatformServerImpl(
    private val server: Server,
) : PlatformServerImpl(), PaperPlatformServer {

    override val port: Int
        get() = server.port
}
