package net.voxelpi.voxcloud.proxy.command.command

import kotlinx.coroutines.async
import kotlinx.coroutines.runBlocking
import net.voxelpi.voxcloud.proxy.ProxyTetherImpl
import net.voxelpi.voxcloud.proxy.api.player.ProxyCloudPlayer
import net.voxelpi.voxcloud.proxy.command.ProxyCloudCommand
import net.voxelpi.voxcloud.proxy.command.ProxyCloudCommandSource
import net.voxelpi.voxcloud.proxy.command.parser.proxyCloudPlayerParser
import net.voxelpi.voxcloud.tether.api.extensions.rankDisplayName
import org.incendo.cloud.CommandManager
import org.incendo.cloud.context.CommandContext
import org.incendo.cloud.kotlin.extension.buildAndRegister

class PlayerCommand(
    private val tether: ProxyTetherImpl,
) : ProxyCloudCommand {

    override fun register(manager: CommandManager<out ProxyCloudCommandSource<*, *>>) {
        manager.buildAndRegister("cloud") {
            permission = "voxcloud.command.player.info"

            literal("player")
            required("player", proxyCloudPlayerParser())

            handler(::handlePlayerInfo)

            registerCopy("info") {}
        }
    }

    private fun handlePlayerInfo(context: CommandContext<out ProxyCloudCommandSource<*, *>>) {
        val sender = context.sender()
        val player: ProxyCloudPlayer = context["player"]

        val (playTime, firstOnline) = runBlocking {
            val playTime = async { tether.cloud.userSessionService.formattedPlayTime(player.async()) }
            val firstOnline = async { tether.cloud.userSessionService.formattedFirstOnline(player.async()) }

            return@runBlocking Pair(playTime.await(), firstOnline.await())
        }

        tether.messageService.sendPlayerInfo(
            sender,
            player.name,
            player.uniqueId.toString(),
            player.rankDisplayName(),
            player.proxy.name,
            player.proxy.id.uniqueId.toString(),
            player.server?.name ?: "---",
            player.server?.id?.uniqueId?.toString() ?: "",
            firstOnline,
            playTime
        )
    }
}
