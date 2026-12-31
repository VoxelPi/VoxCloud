package net.voxelpi.voxcloud.controller.api.event.instance.server

import net.voxelpi.voxcloud.controller.api.event.instance.InstanceUnregisterEvent
import net.voxelpi.voxcloud.controller.api.instance.server.ControllerServer

/**
 * Fired after a server has been unregistered.
 */
public data class ServerUnregisterEvent(
    override val server: ControllerServer,
) : ServerEvent, InstanceUnregisterEvent
