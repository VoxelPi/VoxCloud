package net.voxelpi.voxcloud.controller.command.command

import net.voxelpi.event.annotation.Subscribe
import net.voxelpi.voxcloud.controller.command.CloudCommandManager
import net.voxelpi.voxcloud.controller.command.CommandsRegistrationEvent
import net.voxelpi.voxcloud.controller.command.parser.instanceParser
import net.voxelpi.voxcloud.controller.instance.ControllerInstanceImpl
import org.incendo.cloud.kotlin.extension.buildAndRegister
import org.incendo.cloud.kotlin.extension.getOrNull
import org.incendo.cloud.parser.standard.BooleanParser.booleanParser
import org.incendo.cloud.parser.standard.StringParser.greedyStringParser

class InstanceCommand {

    @Subscribe
    fun handle(event: CommandsRegistrationEvent) {
        val commandManager = event.commandManager

        commandManager.buildAndRegister("instances") {
            literal("list")

            handler { context ->
                val instanceService = context[CloudCommandManager.INSTANCE_SERVICE_KEY]
                context.sender().sendMessage("There are currently ${instanceService.servers().size} servers online")
            }
        }

        commandManager.buildAndRegister("instance") {
            required("instance", instanceParser())
            literal("execute")
            required("command", greedyStringParser())

            handler { context ->
                val instance: ControllerInstanceImpl = context["instance"]
                val command: String = context["command"]

                runCatching { instance.process.executeCommand(command) }.getOrElse {
                    context.sender().sendMessage("Command failed. ${it.message}")
                    return@handler
                }
                context.sender().sendMessage("Command executed")
            }
        }

        commandManager.buildAndRegister("instance") {
            required("instance", instanceParser())
            literal("logs")
            optional("value", booleanParser()) {}

            handler { context ->
                val instance: ControllerInstanceImpl = context["instance"]

                val value: Boolean = context.getOrNull("value") ?: !instance.process.logOutput
                instance.process.logOutput = value
            }
        }

        commandManager.buildAndRegister("instance") {
            required("instance", instanceParser())
            literal("start")

            handler { context ->
                val instance: ControllerInstanceImpl = context["instance"]

                if (instance.process.alive) {
                    context.sender().sendMessage("Instance is already started")
                    return@handler
                }

                instance.start().getOrElse {
                    context.sender().sendMessage("Failed to start instance: ${it.message}")
                    return@handler
                }
            }
        }

        commandManager.buildAndRegister("instance") {
            required("instance", instanceParser())
            literal("stop")

            handler { context ->
                val instance: ControllerInstanceImpl = context["instance"]

                if (!instance.process.alive) {
                    context.sender().sendMessage("Instance is already stopped")
                    return@handler
                }

                instance.stop().getOrElse {
                    context.sender().sendMessage("Failed to stop instance: ${it.message}")
                    return@handler
                }
            }
        }

        commandManager.buildAndRegister("instance") {
            required("instance", instanceParser())
            literal("kill")

            handler { context ->
                val instance: ControllerInstanceImpl = context["instance"]

                if (!instance.process.alive) {
                    context.sender().sendMessage("Instance is already stopped")
                    return@handler
                }

                instance.stop(force = true).getOrElse {
                    context.sender().sendMessage("Failed to kill instance: ${it.message}")
                    return@handler
                }
                context.sender().sendMessage("Instance killed")
            }
        }

        commandManager.buildAndRegister("instance") {
            required("instance", instanceParser())
            literal("info")

            handler { context ->
                val instance: ControllerInstanceImpl = context["instance"]

                val propertiesState = instance.properties.state()
                val propertiesMessage = propertiesState.data.toList().joinToString("\n") { "  - ${it.first}: ${it.second}" }

                val tagsState = instance.tags.state()
                val tagsMessage = tagsState.data.sortedBy { it.asString() }.joinToString("\n") { "  - $it" }

                val message = "Info about instance ${instance.id}\nId: ${instance.id.qualifier}\nProperties: [${propertiesState.data.size}]\n$propertiesMessage\nTags: [${tagsState.data.size}]\n$tagsMessage"

                context.sender().sendMessage(message)
            }
        }
    }
}
