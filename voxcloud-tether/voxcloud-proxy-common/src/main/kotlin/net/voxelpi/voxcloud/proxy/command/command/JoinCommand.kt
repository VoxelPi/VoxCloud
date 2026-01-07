package net.voxelpi.voxcloud.proxy.command.command

import net.kyori.adventure.text.minimessage.MiniMessage.miniMessage
import net.voxelpi.voxcloud.proxy.command.ProxyCloudCommand
import net.voxelpi.voxcloud.proxy.command.ProxyCloudCommandService
import net.voxelpi.voxcloud.proxy.command.ProxyCloudCommandSource
import org.incendo.cloud.CommandManager
import org.incendo.cloud.kotlin.extension.buildAndRegister
import org.incendo.cloud.kotlin.extension.suggestionProvider
import org.incendo.cloud.parser.standard.StringParser.stringParser
import org.incendo.cloud.suggestion.SuggestionProvider

object JoinCommand : ProxyCloudCommand {

    override fun register(manager: CommandManager<out ProxyCloudCommandSource<*, *>>) {
        manager.buildAndRegister("join") {
            permission = "voxcloud.command.join"

            required("queue", stringParser()) {
                suggestionProvider = SuggestionProvider.blockingStrings { context, _ ->
                    val tether = context[ProxyCloudCommandService.PROXY_TETHER_KEY]
                    tether.proxy.joinQueueService.joinQueueIds()
                }
            }

            handler { context ->
                val tether = context[ProxyCloudCommandService.PROXY_TETHER_KEY]
                val queueId: String = context["queue"]

                val sender = context.sender()
                if (sender !is ProxyCloudCommandSource.Player) {
                    tether.messageService.sendErrorOnlyPlayers(sender)
                    return@handler
                }
                val player = sender.player

                if (queueId !in tether.proxy.joinQueueService.joinQueueIds()) {
                    tether.messageService.sendErrorNoQueueFound(sender, queueId)
                    return@handler
                }

                val queue = tether.proxy.joinQueueService.playerJoinQueue(player, queueId).getOrElse {
                    tether.messageService.sendErrorGeneric(sender)
                    tether.logger.error("Unable to add player ${player.name} to queue $queueId", it)
                    return@handler
                }

                if (queue != null) {
                    tether.messageService.sendQueueJoinQueue(sender, miniMessage().deserialize(queue.name))
                }
            }
        }
        manager.buildAndRegister("canceljoin") {
            permission = "voxcloud.command.canceljoin"

            handler { context ->
                val tether = context[ProxyCloudCommandService.PROXY_TETHER_KEY]

                val sender = context.sender()
                if (sender !is ProxyCloudCommandSource.Player) {
                    tether.messageService.sendErrorOnlyPlayers(sender)
                    return@handler
                }
                val player = sender.player

                val queue = tether.proxy.joinQueueService.playerLeaveQueue(player)
                if (queue != null) {
                    tether.messageService.sendQueueLeaveQueue(sender, miniMessage().deserialize(queue.name))
                } else {
                    tether.messageService.sendQueueNotInQueue(sender)
                }
            }
        }
    }
}
