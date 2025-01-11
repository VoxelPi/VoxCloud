package net.voxelpi.voxcloud.proxy.velocity.command

import com.velocitypowered.api.command.CommandSource
import org.incendo.cloud.CommandManager

interface VelocityVoxCloudBaseCommand {

    fun register(manager: CommandManager<CommandSource>)
}
