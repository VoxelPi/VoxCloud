package net.voxelpi.voxcloud.controller.command.command

import net.voxelpi.event.annotation.Subscribe
import net.voxelpi.voxcloud.controller.command.CommandsRegistrationEvent
import org.incendo.cloud.kotlin.extension.buildAndRegister

class ServerCommand {

    @Subscribe
    fun handle(event: CommandsRegistrationEvent) {
        val controller = event.controller
        val commandManager = event.commandManager

        commandManager.buildAndRegister("servers") {
            handler { context ->
                context.sender().sendMessage("There are currently ${controller.instanceService.serverCount()} servers online: [${controller.instanceService.servers().joinToString(",") { it.name }}]")
            }
        }

        commandManager.buildAndRegister("servers") {
            literal("list")

            handler { context ->
                context.sender().sendMessage("There are currently ${controller.instanceService.serverCount()} servers online: [${controller.instanceService.servers().joinToString(",") { it.name }}]")
            }
        }
    }
}
