package net.voxelpi.voxcloud.proxy.velocity.command

import com.velocitypowered.api.plugin.PluginContainer
import com.velocitypowered.api.proxy.ProxyServer
import net.voxelpi.voxcloud.proxy.velocity.VelocityProxyTetherImpl
import net.voxelpi.voxcloud.proxy.velocity.command.command.WhereAmICommand
import org.incendo.cloud.SenderMapper
import org.incendo.cloud.execution.ExecutionCoordinator
import org.incendo.cloud.velocity.VelocityCommandManager

class VelocityVoxCloudCommandService(
    tether: VelocityProxyTetherImpl,
    pluginContainer: PluginContainer,
    proxy: ProxyServer,
) {

    val commandManager = VelocityCommandManager(
        pluginContainer,
        proxy,
        ExecutionCoordinator.simpleCoordinator(),
        SenderMapper.identity(),
    )

    init {
        // Use native number argument types.
        commandManager.brigadierManager().setNativeNumberSuggestions(true)

        // Register commands.
        WhereAmICommand(tether).register(commandManager)
    }
}
