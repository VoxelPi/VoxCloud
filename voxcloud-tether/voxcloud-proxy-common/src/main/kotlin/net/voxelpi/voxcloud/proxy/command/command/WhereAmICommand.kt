package net.voxelpi.voxcloud.proxy.command.command

import net.kyori.adventure.text.Component
import net.voxelpi.voxcloud.proxy.ProxyTetherImpl
import net.voxelpi.voxcloud.proxy.api.player.ProxyCloudPlayer
import net.voxelpi.voxcloud.proxy.command.ProxyCloudCommand
import net.voxelpi.voxcloud.proxy.command.ProxyCloudCommandSource
import net.voxelpi.voxcloud.proxy.command.parser.proxyCloudPlayerParser
import net.voxelpi.voxcloud.tether.api.extensions.rankColor
import org.incendo.cloud.CommandManager
import org.incendo.cloud.kotlin.extension.buildAndRegister

class WhereAmICommand(
    private val tether: ProxyTetherImpl,
) : ProxyCloudCommand {

    override fun register(manager: CommandManager<out ProxyCloudCommandSource<*, *>>) {
        manager.buildAndRegister("whereami") {
            permission = "voxcloud.command.whereami.self"

            handler { context ->
                val sender = context.sender()
                if (sender !is ProxyCloudCommandSource.Player) {
                    tether.messageService.sendErrorOnlyPlayers(sender)
                    return@handler
                }

                val proxyId = tether.id
                val serverId = sender.player.server?.id
                tether.messageService.sendWhereAmISelf(sender, proxyId, serverId)
            }
        }

        manager.buildAndRegister("whereami") {
            permission = "voxcloud.command.whereami.other"

            required("player", proxyCloudPlayerParser())

            handler { context ->
                val sender = context.sender()
                val player: ProxyCloudPlayer = context["player"]

                val proxyId = tether.id
                val serverId = player.server?.id
                tether.messageService.sendWhereAmIOther(
                    sender,
                    Component.text(player.username).color(player.rankColor()),
                    proxyId,
                    serverId,
                )
            }
        }
    }
}
