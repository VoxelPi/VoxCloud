package net.voxelpi.voxcloud.controller.command.command

import net.voxelpi.event.annotation.Subscribe
import net.voxelpi.voxcloud.controller.command.CloudCommandManager
import net.voxelpi.voxcloud.controller.command.CommandsRegistrationEvent
import org.incendo.cloud.kotlin.extension.buildAndRegister

class PlayerCommand {

    @Subscribe
    fun handle(event: CommandsRegistrationEvent) {
        val commandManager = event.commandManager

        commandManager.buildAndRegister("players") {
            literal("list")

            handler { context ->
                val playerService = context[CloudCommandManager.PLAYER_SERVICE_KEY]
                val players = playerService.players()
                context.sender().sendMessage(
                    "There are currently ${players.size} players online: ${
                        players.joinToString("\n", "\n") { player ->
                            "  - ${player.name} (${player.uniqueId}) ${player.server?.let { "on ${it.name} (${it.id.uniqueId})" } ?: ""}"
                        }
                    }"
                )
            }
        }
    }
}
