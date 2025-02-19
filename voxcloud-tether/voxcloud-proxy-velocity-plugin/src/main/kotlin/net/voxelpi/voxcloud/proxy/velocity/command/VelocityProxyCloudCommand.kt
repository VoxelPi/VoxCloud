package net.voxelpi.voxcloud.proxy.velocity.command

import org.incendo.cloud.CommandManager

interface VelocityProxyCloudCommand {

    fun register(manager: CommandManager<VelocityProxyCloudCommandSource>)
}
