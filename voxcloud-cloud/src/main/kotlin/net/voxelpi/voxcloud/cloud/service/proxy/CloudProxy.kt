package net.voxelpi.voxcloud.cloud.service.proxy

import net.voxelpi.voxcloud.api.service.NetworkServiceId
import net.voxelpi.voxcloud.api.service.proxy.NetworkProxy
import net.voxelpi.voxcloud.cloud.service.CloudService

class CloudProxy : CloudService(), NetworkProxy {
    override val serviceId: NetworkServiceId
        get() = TODO("Not yet implemented")
}
