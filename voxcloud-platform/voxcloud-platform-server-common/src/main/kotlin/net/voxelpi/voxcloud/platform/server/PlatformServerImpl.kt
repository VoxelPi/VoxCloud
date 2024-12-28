package net.voxelpi.voxcloud.platform.server

import net.voxelpi.voxcloud.platform.PlatformServiceImpl
import net.voxelpi.voxcloud.platform.server.api.PlatformServer

abstract class PlatformServerImpl : PlatformServiceImpl(), PlatformServer {

    override val name: String
        get() = serviceId.name
}
