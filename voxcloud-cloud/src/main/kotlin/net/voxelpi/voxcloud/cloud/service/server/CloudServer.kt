package net.voxelpi.voxcloud.cloud.service.server

import net.voxelpi.voxcloud.api.service.NetworkServiceId
import net.voxelpi.voxcloud.api.service.server.NetworkServer
import net.voxelpi.voxcloud.cloud.service.CloudService

class CloudServer : CloudService(), NetworkServer {

    override val name: String
        get() = TODO("Not yet implemented")
    override val port: Int
        get() = TODO("Not yet implemented")
    override val serviceId: NetworkServiceId
        get() = TODO("Not yet implemented")
}
