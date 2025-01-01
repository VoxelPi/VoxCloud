package net.voxelpi.voxcloud.server

import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.server.api.TetherServer
import net.voxelpi.voxcloud.tether.TetherInstanceImpl

class TetherServerImpl(
    serviceId: CloudId,
) : TetherInstanceImpl(serviceId), TetherServer {

    override val port: Int
        get() = TODO("Not yet implemented")
}
