package net.voxelpi.voxcloud.controller.instance.proxy

import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.controller.instance.ControllerInstanceConfig

data class ControllerProxyConfig(
    override val platform: InstancePlatform.Proxy,
    override val port: Int,
) : ControllerInstanceConfig {

    override val id: CloudId = CloudId.create(CloudId.PROXY_NAME)
}
