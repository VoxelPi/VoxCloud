package net.voxelpi.voxcloud.controller.instance.proxy

import net.voxelpi.voxcloud.cloud.api.instance.proxy.CloudProxy
import net.voxelpi.voxcloud.controller.CloudControllerImpl
import net.voxelpi.voxcloud.controller.instance.ControllerInstance
import java.nio.file.Path

class ControllerProxy(
    cloud: CloudControllerImpl,
    override val config: ControllerProxyConfig,
    template: ControllerProxyTemplate,
    directory: Path,
) : ControllerInstance(cloud, config.serviceId, template, directory), CloudProxy {

    override val platform: ControllerProxyPlatform
        get() = this.config.platform

    override fun applicationPath(): Path {
        return directory.resolve("velocity.jar") // TODO: Hardcoded for now.
    }
}
