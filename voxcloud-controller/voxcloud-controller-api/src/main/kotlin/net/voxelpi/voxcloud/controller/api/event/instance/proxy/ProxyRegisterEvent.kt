package net.voxelpi.voxcloud.controller.api.event.instance.proxy

import net.voxelpi.voxcloud.controller.api.event.instance.InstanceRegisterEvent
import net.voxelpi.voxcloud.controller.api.instance.proxy.ControllerProxy

/**
 * Fired after a new proxy has been registered.
 */
public data class ProxyRegisterEvent(
    override val proxy: ControllerProxy,
) : ProxyEvent, InstanceRegisterEvent
