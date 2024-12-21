package net.voxelpi.voxcloud.cloud.service.proxy

import net.voxelpi.voxcloud.cloud.service.CloudServiceConfig
import net.voxelpi.voxcloud.network.api.service.NetworkServiceId
import net.voxelpi.voxcloud.network.api.service.proxy.NetworkProxy
import java.util.UUID

data class CloudProxyConfig(
    override val platform: CloudProxyPlatform,
    override val port: Int,
) : CloudServiceConfig {

    override val serviceId: NetworkServiceId = NetworkServiceId.Simple(UUID.randomUUID(), NetworkProxy.SERVICE_NAME)
}
