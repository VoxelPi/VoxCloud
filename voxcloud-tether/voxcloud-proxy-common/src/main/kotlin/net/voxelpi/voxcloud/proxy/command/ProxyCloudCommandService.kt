package net.voxelpi.voxcloud.proxy.command

import net.voxelpi.voxcloud.proxy.ProxyTetherImpl
import net.voxelpi.voxcloud.proxy.command.command.HubCommand
import net.voxelpi.voxcloud.proxy.command.command.PingCommand
import net.voxelpi.voxcloud.proxy.command.command.PlayerCommand
import net.voxelpi.voxcloud.proxy.command.command.UserCommand
import net.voxelpi.voxcloud.proxy.command.command.WhereAmICommand
import org.incendo.cloud.CommandManager

abstract class ProxyCloudCommandService {

    abstract val commandManager: CommandManager<out ProxyCloudCommandSource<*, *>>

    protected fun registerCommonCommands(tether: ProxyTetherImpl) {
        HubCommand(tether).register(commandManager)
        PingCommand(tether).register(commandManager)
        PlayerCommand(tether).register(commandManager)
        UserCommand(tether).register(commandManager)
        WhereAmICommand(tether).register(commandManager)
    }
}
