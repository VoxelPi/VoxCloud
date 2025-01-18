package net.voxelpi.voxcloud.controller.api.instance.proxy

import net.voxelpi.voxcloud.cloud.api.instance.proxy.CloudProxy
import net.voxelpi.voxcloud.controller.api.instance.ControllerInstance

public interface ControllerProxy : CloudProxy, ControllerInstance {

    override val config: ControllerProxyConfig
}
