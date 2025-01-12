package net.voxelpi.voxcloud.server

import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.server.api.TetherServer
import net.voxelpi.voxcloud.tether.TetherInstanceImpl

class TetherServerImpl(
    id: CloudId,
    override val platform: InstancePlatform.Server,
) : TetherInstanceImpl(id), TetherServer {

    override val port: Int
        get() = TODO("Not yet implemented")
}
