package net.voxelpi.voxcloud.cloud.command.command

import net.voxelpi.event.annotation.Subscribe
import net.voxelpi.voxcloud.cloud.command.CommandsRegistrationEvent
import org.incendo.cloud.description.Description
import org.incendo.cloud.kotlin.extension.buildAndRegister

class ClearCommand {

    @Subscribe
    fun handle(event: CommandsRegistrationEvent) {
        val cloud = event.cloud
        val commandManager = event.commandManager

        commandManager.buildAndRegister("clear", Description.description("Clears the console")) {
            handler { _ ->
                cloud.console.clear()
                cloud.console.printHeader()
            }
        }
    }
}
