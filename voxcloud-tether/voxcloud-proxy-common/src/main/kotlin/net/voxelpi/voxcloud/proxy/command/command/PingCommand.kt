package net.voxelpi.voxcloud.proxy.command.command

import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor
import net.kyori.adventure.text.format.TextColor
import net.voxelpi.mclib.api.profile.MinecraftIdentity
import net.voxelpi.voxcloud.proxy.ProxyTetherImpl
import net.voxelpi.voxcloud.proxy.command.ProxyCloudCommand
import net.voxelpi.voxcloud.proxy.command.ProxyCloudCommandSource
import net.voxelpi.voxcloud.tether.api.extensions.rankColor
import org.incendo.cloud.CommandManager
import org.incendo.cloud.kotlin.extension.buildAndRegister
import org.incendo.cloud.kotlin.extension.suggestionProvider
import org.incendo.cloud.parser.standard.StringParser.stringParser
import org.incendo.cloud.suggestion.SuggestionProvider

class PingCommand(
    private val tether: ProxyTetherImpl,
) : ProxyCloudCommand {

    override fun register(manager: CommandManager<out ProxyCloudCommandSource<*, *>>) {
        manager.buildAndRegister("ping") {
            permission = "voxcloud.ping.self"

            handler { context ->
                val sender = context.sender()
                if (sender !is ProxyCloudCommandSource.Player) {
                    tether.messageService.sendErrorOnlyPlayers(sender)
                    return@handler
                }

                val player = sender.player
                val ping = player.ping
                tether.messageService.sendPingSelf(sender, Component.text(ping, pingColor(ping)))
            }
        }

        manager.buildAndRegister("ping") {
            permission = "voxcloud.ping.self"

            required("player", stringParser()) {
                suggestionProvider = SuggestionProvider.blockingStrings { _, _ ->
                    tether.cloudPlayerService.playerIdentities().map(MinecraftIdentity::username)
                }
            }

            handler { context ->
                val sender = context.sender()

                val username: String = context["player"]
                val player = tether.cloudPlayerService.player(username) ?: run {
                    tether.messageService.sendErrorPlayerNotFound(sender, username)
                    return@handler
                }

                val ping = player.ping
                tether.messageService.sendPingOther(sender, Component.text(player.username).color(player.rankColor()), Component.text(ping, pingColor(ping)))
            }
        }
    }

    private fun pingColor(ping: Long): TextColor {
        return when {
            ping <= 40 -> NamedTextColor.GREEN
            ping <= 80 -> NamedTextColor.YELLOW
            else -> NamedTextColor.RED
        }
    }
}
