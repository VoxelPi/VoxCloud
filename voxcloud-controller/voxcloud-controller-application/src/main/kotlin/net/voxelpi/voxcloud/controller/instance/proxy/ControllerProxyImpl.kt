package net.voxelpi.voxcloud.controller.instance.proxy

import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.controller.CloudControllerImpl
import net.voxelpi.voxcloud.controller.api.instance.proxy.ControllerProxy
import net.voxelpi.voxcloud.controller.api.instance.proxy.ControllerProxyConfig
import net.voxelpi.voxcloud.controller.instance.ControllerInstanceImpl
import java.nio.file.Path

class ControllerProxyImpl(
    controller: CloudControllerImpl,
    override val config: ControllerProxyConfig,
    directory: Path,
    port: Int,
) : ControllerInstanceImpl(controller, config, directory, port), ControllerProxy {

    override val platform: InstancePlatform.Proxy
        get() = config.platform
}
