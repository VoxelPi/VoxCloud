package net.voxelpi.voxcloud.controller.api.event.instance.proxy

import net.voxelpi.voxcloud.controller.api.event.instance.InstanceUnregisterEvent
import net.voxelpi.voxcloud.controller.api.instance.proxy.ControllerProxy

/**
 * Fired after a proxy has been unregistered.
 */
public data class ProxyUnregisterEvent(
    override val proxy: ControllerProxy,
) : ProxyEvent, InstanceUnregisterEvent
