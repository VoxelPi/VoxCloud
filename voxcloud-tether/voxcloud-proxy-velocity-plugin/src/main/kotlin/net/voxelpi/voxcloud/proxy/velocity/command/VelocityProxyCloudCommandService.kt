package net.voxelpi.voxcloud.proxy.velocity.command

import com.velocitypowered.api.command.CommandSource
import com.velocitypowered.api.plugin.PluginContainer
import com.velocitypowered.api.proxy.Player
import com.velocitypowered.api.proxy.ProxyServer
import net.voxelpi.voxcloud.proxy.command.ProxyCloudCommandService
import net.voxelpi.voxcloud.proxy.command.ProxyCloudCommandSource
import net.voxelpi.voxcloud.proxy.velocity.VelocityProxyTetherImpl
import net.voxelpi.voxcloud.proxy.velocity.command.command.WhereAmI2Command
import net.voxelpi.voxcloud.proxy.velocity.player.VelocityTetherPlayerImpl
import org.incendo.cloud.SenderMapper
import org.incendo.cloud.execution.ExecutionCoordinator
import org.incendo.cloud.velocity.VelocityCommandManager

class VelocityProxyCloudCommandService(
    private val tether: VelocityProxyTetherImpl,
    pluginContainer: PluginContainer,
    proxy: ProxyServer,
) : ProxyCloudCommandService() {

    override val commandManager: VelocityCommandManager<VelocityProxyCloudCommandSource> = VelocityCommandManager(
        pluginContainer,
        proxy,
        ExecutionCoordinator.simpleCoordinator(),
        SenderMapper.create<CommandSource, ProxyCloudCommandSource<CommandSource, VelocityTetherPlayerImpl>>(
            this::mapPlatformCommandSource,
            ProxyCloudCommandSource<CommandSource, VelocityTetherPlayerImpl>::platformCommandSource,
        ),
    )

    init {
        // Use native number argument types.
        commandManager.brigadierManager().setNativeNumberSuggestions(true)

        // Register common commands.
        registerCommonCommands(tether)

        // Register platform specific commands.
        WhereAmI2Command(tether).register(commandManager)
    }

    private fun mapPlatformCommandSource(platformSource: CommandSource): VelocityProxyCloudCommandSource {
        return when (platformSource) {
            is Player -> ProxyCloudCommandSource.Player(platformSource, tether.tetherPlayerService.player(platformSource))
            else -> ProxyCloudCommandSource.System(platformSource, platformSource)
        }
    }
}
