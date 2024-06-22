package net.voxelpi.voxcloud.cloud.command.command

import net.voxelpi.event.annotation.Subscribe
import net.voxelpi.voxcloud.cloud.command.CommandsRegistrationEvent
import org.incendo.cloud.kotlin.extension.buildAndRegister

class ServiceCommand {

    @Subscribe
    fun handle(event: CommandsRegistrationEvent) {
        val cloud = event.cloud
        val commandManager = event.commandManager

        commandManager.buildAndRegister("services") {
            literal("list")

            handler { context ->
                context.sender().sendMessage("There are currently ${cloud.serviceService.servers().size} servers online")
            }
        }
    }
}
