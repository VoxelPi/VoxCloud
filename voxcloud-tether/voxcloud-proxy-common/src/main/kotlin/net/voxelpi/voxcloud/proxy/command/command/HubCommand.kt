package net.voxelpi.voxcloud.proxy.command.command

import net.voxelpi.voxcloud.cloud.api.instance.server.ServerTags
import net.voxelpi.voxcloud.cloud.api.util.containsAll
import net.voxelpi.voxcloud.proxy.ProxyTetherImpl
import net.voxelpi.voxcloud.proxy.command.ProxyCloudCommand
import net.voxelpi.voxcloud.proxy.command.ProxyCloudCommandSource
import org.incendo.cloud.CommandManager
import org.incendo.cloud.kotlin.extension.buildAndRegister

class HubCommand(
    private val tether: ProxyTetherImpl,
) : ProxyCloudCommand {

    override fun register(manager: CommandManager<out ProxyCloudCommandSource<*, *>>) {
        manager.buildAndRegister("hub", aliases = arrayOf("l", "lobby", "leave")) {
            permission = "voxcloud.command.hub"

            handler { context ->
                val player = context.sender()
                if (player !is ProxyCloudCommandSource.Player) {
                    return@handler
                }

                // Check if the player is already on a lobby server.
                if (player.player.server?.tags?.contains(ServerTags.LOBBY) == true) {
                    tether.messageService.sendErrorAlreadyOnLobby(player)
                    return@handler
                }

                // Check if there is any open lobby server currently online.
                val server = tether.proxy.instanceService.selectServer(containsAll(ServerTags.LOBBY, ServerTags.OPEN))
                if (server == null) {
                    tether.messageService.sendErrorNoLobbyFound(player)
                    return@handler
                }

                // Send the player to an open lobby server.
                player.player.sendToServer(server, silent = true)
                tether.messageService.sendHubSuccess(player)
            }
        }
    }
}
