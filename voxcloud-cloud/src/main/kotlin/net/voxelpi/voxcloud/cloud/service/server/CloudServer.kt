package net.voxelpi.voxcloud.cloud.service.server

import net.voxelpi.voxcloud.api.service.NetworkServiceId
import net.voxelpi.voxcloud.api.service.server.NetworkServer
import net.voxelpi.voxcloud.cloud.VoxCloud
import net.voxelpi.voxcloud.cloud.service.CloudService
import net.voxelpi.voxcloud.cloud.service.CloudServiceGroup
import java.util.UUID

class CloudServer(
    cloud: VoxCloud,
    override val group: CloudServerGroup,
    index: Int,
) : CloudService(cloud, group), NetworkServer {

    override val name: String
        get() = serviceId.name
    override val port: Int
        get() = TODO("Not yet implemented")

    override val serviceId: NetworkServiceId = NetworkServiceId(UUID.randomUUID(), group.id, index)
}
