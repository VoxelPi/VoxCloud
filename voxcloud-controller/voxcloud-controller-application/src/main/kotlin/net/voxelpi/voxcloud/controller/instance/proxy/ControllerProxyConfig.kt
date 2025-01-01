package net.voxelpi.voxcloud.controller.instance.proxy

import net.voxelpi.voxcloud.cloud.api.NetworkId
import net.voxelpi.voxcloud.cloud.api.instance.proxy.CloudProxy
import net.voxelpi.voxcloud.controller.instance.ControllerInstanceConfig
import java.util.UUID

data class ControllerProxyConfig(
    override val platform: ControllerProxyPlatform,
    override val port: Int,
) : ControllerInstanceConfig {

    override val serviceId: NetworkId = NetworkId.Simple(UUID.randomUUID(), CloudProxy.SERVICE_NAME)
}
