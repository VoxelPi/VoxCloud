package net.voxelpi.voxcloud.server

import net.voxelpi.voxcloud.server.api.TetherServer
import net.voxelpi.voxcloud.tether.TetherInstanceImpl

class TetherServerImpl : TetherInstanceImpl(), TetherServer {

    override val name: String
        get() = serviceId.name

    override val port: Int
        get() = TODO("Not yet implemented")
}
