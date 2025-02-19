package net.voxelpi.voxcloud.proxy.command.command

import net.voxelpi.voxcloud.proxy.ProxyTetherImpl
import net.voxelpi.voxcloud.proxy.command.ProxyCloudCommand
import net.voxelpi.voxcloud.proxy.command.ProxyCloudCommandSource
import org.incendo.cloud.CommandManager
import org.incendo.cloud.kotlin.extension.buildAndRegister

class WhereAmICommand(
    private val tether: ProxyTetherImpl,
) : ProxyCloudCommand {

    override fun register(manager: CommandManager<out ProxyCloudCommandSource<*, *>>) {
        manager.buildAndRegister("whereami") {
            permission = "voxcloud.command.whereami"

            flag("full", aliases = arrayOf("f"))

            handler { context ->
                val player = context.sender()
                if (player !is ProxyCloudCommandSource.Player) {
                    return@handler
                }

                val fullInfo = context.flags().isPresent("full")

                val proxyId = tether.id
                val serverId = player.player.server?.id

                player.sendMessage(tether.messageService.prefix())
                if (fullInfo) {
                    player.sendRichMessage("You are on server: ${serverId?.qualifier} proxy: ${proxyId.qualifier}")
                } else {
                    player.sendRichMessage("You are on server: ${serverId?.qualifier}")
                }
            }
        }
    }
}
