package net.voxelpi.voxcloud.proxy.command

import org.incendo.cloud.CommandManager

interface ProxyCloudCommand {

    fun register(manager: CommandManager<out ProxyCloudCommandSource<*, *>>)
}
