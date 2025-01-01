package net.voxelpi.voxcloud.server

import net.voxelpi.voxcloud.server.api.PlatformServer
import net.voxelpi.voxcloud.tether.SelfInstanceImpl

abstract class PlatformServerImpl : SelfInstanceImpl(), PlatformServer {

    override val name: String
        get() = serviceId.name
}
