package net.voxelpi.voxcloud.controller.api.event.instance.server

import net.voxelpi.voxcloud.controller.api.event.instance.InstanceEvent
import net.voxelpi.voxcloud.controller.api.instance.ControllerInstance
import net.voxelpi.voxcloud.controller.api.instance.server.ControllerServer

public interface ServerEvent : InstanceEvent {

    /**
     * The affected server.
     */
    public val server: ControllerServer

    override val instance: ControllerInstance
        get() = server
}
