package net.voxelpi.voxcloud.controller.api.event.instance.server

import net.voxelpi.voxcloud.controller.api.event.instance.InstanceRegisterEvent
import net.voxelpi.voxcloud.controller.api.instance.server.ControllerServer

/**
 * Fired after a new server has been registered.
 */
public data class ServerRegisterEvent(
    override val server: ControllerServer,
) : ServerEvent, InstanceRegisterEvent
