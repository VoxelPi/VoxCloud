package net.voxelpi.voxcloud.controller.command

import net.voxelpi.voxcloud.controller.CloudControllerImpl

@JvmRecord
data class CommandsRegistrationEvent(
    val controller: CloudControllerImpl,
    val commandManager: CloudCommandManager,
)
