package net.voxelpi.voxcloud.controller.command.command

import net.voxelpi.event.annotation.Subscribe
import net.voxelpi.voxcloud.controller.command.CommandsRegistrationEvent
import org.incendo.cloud.description.Description
import org.incendo.cloud.kotlin.extension.buildAndRegister

class StopCommand {

    @Subscribe
    fun handle(event: CommandsRegistrationEvent) {
        val controller = event.controller
        val commandManager = event.commandManager

        commandManager.buildAndRegister("stop", Description.description("Stops the cloud"), arrayOf("exit")) {
            handler { context ->
                controller.stop()
            }
        }
    }
}
