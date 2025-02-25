package net.voxelpi.voxcloud.controller.command.command

import net.voxelpi.event.annotation.Subscribe
import net.voxelpi.voxcloud.controller.command.CommandsRegistrationEvent
import org.incendo.cloud.kotlin.extension.buildAndRegister

class PlayerCommand {

    @Subscribe
    fun handle(event: CommandsRegistrationEvent) {
        val controller = event.controller
        val commandManager = event.commandManager

        commandManager.buildAndRegister("players") {
            literal("list")

            handler { context ->
                context.sender().sendMessage("There are currently ${controller.cloudPlayerService.players().size} players online:")
            }
        }
    }
}
