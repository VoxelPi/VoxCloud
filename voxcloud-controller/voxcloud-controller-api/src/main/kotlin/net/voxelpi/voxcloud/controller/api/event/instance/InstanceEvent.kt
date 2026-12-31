package net.voxelpi.voxcloud.controller.api.event.instance

import net.voxelpi.voxcloud.controller.api.event.ControllerEvent
import net.voxelpi.voxcloud.controller.api.instance.ControllerInstance

public interface InstanceEvent : ControllerEvent {

    /**
     * The affected instance.
     */
    public val instance: ControllerInstance
}
