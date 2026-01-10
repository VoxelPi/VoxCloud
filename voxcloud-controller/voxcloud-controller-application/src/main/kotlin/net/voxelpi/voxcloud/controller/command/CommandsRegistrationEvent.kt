package net.voxelpi.voxcloud.controller.command

import net.voxelpi.voxcloud.controller.ControllerApplication

@JvmRecord
data class CommandsRegistrationEvent(
    val application: ControllerApplication,
    val commandManager: CloudCommandManager,
)
