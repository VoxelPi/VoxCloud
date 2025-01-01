package net.voxelpi.voxcloud.controller.instance.proxy

import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.controller.instance.ControllerInstanceConfig

data class ControllerProxyConfig(
    override val platform: ControllerProxyPlatform,
    override val port: Int,
) : ControllerInstanceConfig {

    override val serviceId: CloudId = CloudId.create(CloudId.PROXY_NAME)
}
