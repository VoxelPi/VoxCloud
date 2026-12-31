package net.voxelpi.voxcloud.controller.api.event.instance.proxy

import net.voxelpi.voxcloud.controller.api.event.instance.InstanceEvent
import net.voxelpi.voxcloud.controller.api.instance.ControllerInstance
import net.voxelpi.voxcloud.controller.api.instance.proxy.ControllerProxy

public interface ProxyEvent : InstanceEvent {

    /**
     * The affected proxy.
     */
    public val proxy: ControllerProxy

    override val instance: ControllerInstance
        get() = proxy
}
