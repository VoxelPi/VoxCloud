package net.voxelpi.voxcloud.cloud.service.proxy

import net.voxelpi.voxcloud.cloud.VoxCloud
import net.voxelpi.voxcloud.cloud.service.CloudService
import net.voxelpi.voxcloud.network.api.service.NetworkServiceId
import net.voxelpi.voxcloud.network.api.service.proxy.NetworkProxy
import java.util.UUID

class CloudProxy(
    cloud: VoxCloud,
    override val group: CloudProxyGroup,
) : CloudService(cloud, group), NetworkProxy {

    override val serviceId: NetworkServiceId = NetworkServiceId(UUID.randomUUID(), group.id, 1)
}
