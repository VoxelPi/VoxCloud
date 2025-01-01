package net.voxelpi.voxcloud.controller.command

import net.voxelpi.voxcloud.controller.CloudControllerImpl

@JvmRecord
data class CommandsRegistrationEvent(
    val cloud: CloudControllerImpl,
    val commandManager: CloudCommandManager,
)
