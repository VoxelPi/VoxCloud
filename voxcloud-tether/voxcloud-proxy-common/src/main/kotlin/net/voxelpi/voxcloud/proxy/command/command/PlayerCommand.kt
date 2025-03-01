package net.voxelpi.voxcloud.proxy.command.command

import kotlinx.coroutines.async
import kotlinx.coroutines.runBlocking
import net.voxelpi.mclib.api.profile.MinecraftIdentity
import net.voxelpi.voxcloud.proxy.ProxyTetherImpl
import net.voxelpi.voxcloud.proxy.command.ProxyCloudCommand
import net.voxelpi.voxcloud.proxy.command.ProxyCloudCommandSource
import net.voxelpi.voxcloud.tether.api.extensions.rankDisplayName
import org.incendo.cloud.CommandManager
import org.incendo.cloud.context.CommandContext
import org.incendo.cloud.kotlin.extension.buildAndRegister
import org.incendo.cloud.kotlin.extension.suggestionProvider
import org.incendo.cloud.parser.standard.StringParser.stringParser
import org.incendo.cloud.suggestion.SuggestionProvider
import java.util.UUID

class PlayerCommand(
    private val tether: ProxyTetherImpl,
) : ProxyCloudCommand {

    override fun register(manager: CommandManager<out ProxyCloudCommandSource<*, *>>) {
        manager.buildAndRegister("cloud") {
            permission = "voxcloud.command.player.info"

            literal("player")
            required("player", stringParser()) {
                suggestionProvider = SuggestionProvider.blockingStrings { _, _ ->
                    tether.cloudPlayerService.playerIdentities().map(MinecraftIdentity::username)
                }
            }

            handler(::handlePlayerInfo)
        }

        manager.buildAndRegister("cloud") {
            permission = "voxcloud.command.player.info"

            literal("player")
            required("player", stringParser()) {
                suggestionProvider = SuggestionProvider.blockingStrings { _, _ ->
                    tether.cloudPlayerService.playerIdentities().map(MinecraftIdentity::username)
                }
            }
            literal("info")

            handler(::handlePlayerInfo)
        }
    }

    private fun handlePlayerInfo(context: CommandContext<out ProxyCloudCommandSource<*, *>>) {
        val playerIdentification: String = context["player"]

        val player = if (playerIdentification.length <= 16) {
            // Parse identifier as username.
            val username = playerIdentification
            runBlocking { tether.cloudPlayerService.player(username) }
        } else if (playerIdentification.length == 36) {
            // Parse identifier as UUID.
            try {
                val uniqueId = UUID.fromString(playerIdentification)
                runBlocking { tether.cloudPlayerService.player(uniqueId) }
            } catch (_: IllegalArgumentException) {
                tether.messageService.sendErrorUserNotFound(context.sender(), playerIdentification)
                return
            }
        } else {
            tether.messageService.sendErrorUserNotFound(context.sender(), playerIdentification)
            return
        }

        if (player == null) {
            tether.messageService.sendErrorUserNotFound(context.sender(), playerIdentification)
            return
        }

        val (playTime, firstOnline) = runBlocking {
            val playTime = async { tether.cloudUserSessionService.formattedPlayTime(player.user()) }
            val firstOnline = async { tether.cloudUserSessionService.formattedFirstOnline(player.user()) }

            return@runBlocking Pair(playTime.await(), firstOnline.await())
        }

        tether.messageService.sendPlayerInfo(
            context.sender(),
            player.username,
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
