package net.voxelpi.voxcloud.controller.instance.proxy

import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.controller.CloudControllerImpl
import net.voxelpi.voxcloud.controller.api.instance.proxy.ControllerProxy
import net.voxelpi.voxcloud.controller.instance.ControllerInstanceImpl
import java.nio.file.Path

class ControllerProxyImpl(
    cloud: CloudControllerImpl,
    override val config: ControllerProxyConfig,
    template: ControllerProxyTemplate,
    directory: Path,
) : ControllerInstanceImpl(cloud, config.id, template, directory), ControllerProxy {

    override val port: Int
        get() = config.port

    override val platform: InstancePlatform.Proxy
        get() = this.config.platform

    override fun applicationPath(): Path {
        return directory.resolve("velocity.jar") // TODO: Hardcoded for now.
    }
}
