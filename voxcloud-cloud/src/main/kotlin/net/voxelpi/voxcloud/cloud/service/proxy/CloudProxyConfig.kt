package net.voxelpi.voxcloud.cloud.service.proxy

import net.voxelpi.voxcloud.cloud.service.CloudServiceConfig
import net.voxelpi.voxcloud.network.api.NetworkId
import net.voxelpi.voxcloud.network.api.service.proxy.NetworkProxy
import java.util.UUID

data class CloudProxyConfig(
    override val platform: CloudProxyPlatform,
    override val port: Int,
) : CloudServiceConfig {

    override val serviceId: NetworkId = NetworkId.Simple(UUID.randomUUID(), NetworkProxy.SERVICE_NAME)
}
