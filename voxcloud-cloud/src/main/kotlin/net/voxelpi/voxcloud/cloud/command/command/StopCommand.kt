package net.voxelpi.voxcloud.cloud.command.command

import net.voxelpi.event.annotation.Subscribe
import net.voxelpi.voxcloud.cloud.command.CommandsRegistrationEvent
import org.incendo.cloud.description.Description
import org.incendo.cloud.kotlin.extension.buildAndRegister

class StopCommand {

    @Subscribe
    fun handle(event: CommandsRegistrationEvent) {
        val cloud = event.cloud
        val commandManager = event.commandManager

        commandManager.buildAndRegister("stop", Description.description("Stops the cloud"), arrayOf("exit")) {
            handler { context ->
                cloud.stop()
            }
        }
    }
}
