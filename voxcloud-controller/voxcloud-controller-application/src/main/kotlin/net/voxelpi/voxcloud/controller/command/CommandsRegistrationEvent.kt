package net.voxelpi.voxcloud.controller.command

import net.voxelpi.voxcloud.controller.ControllerImpl

@JvmRecord
data class CommandsRegistrationEvent(
    val controller: ControllerImpl,
    val commandManager: CloudCommandManager,
)
