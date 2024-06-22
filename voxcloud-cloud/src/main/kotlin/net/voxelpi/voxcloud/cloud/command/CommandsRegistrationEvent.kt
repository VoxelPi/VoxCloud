package net.voxelpi.voxcloud.cloud.command

import net.voxelpi.voxcloud.cloud.VoxCloud

@JvmRecord
data class CommandsRegistrationEvent(
    val cloud: VoxCloud,
    val commandManager: CloudCommandManager,
)
