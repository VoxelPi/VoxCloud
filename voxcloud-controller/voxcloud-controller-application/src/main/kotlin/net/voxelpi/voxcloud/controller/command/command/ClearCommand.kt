package net.voxelpi.voxcloud.controller.command.command

import net.voxelpi.event.annotation.Subscribe
import net.voxelpi.voxcloud.controller.command.CommandsRegistrationEvent
import org.incendo.cloud.description.Description
import org.incendo.cloud.kotlin.extension.buildAndRegister

class ClearCommand {

    @Subscribe
    fun handle(event: CommandsRegistrationEvent) {
        val controller = event.application
        val commandManager = event.commandManager

        commandManager.buildAndRegister("clear", Description.description("Clears the console")) {
            handler { _ ->
                controller.console.clear()
                controller.console.printHeader()
            }
        }
    }
}
