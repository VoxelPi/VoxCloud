package net.voxelpi.voxcloud.controller.command.command

import net.voxelpi.event.annotation.Subscribe
import net.voxelpi.voxcloud.controller.command.CommandsRegistrationEvent
import org.incendo.cloud.kotlin.extension.buildAndRegister
import org.incendo.cloud.kotlin.extension.getOrNull
import org.incendo.cloud.kotlin.extension.suggestionProvider
import org.incendo.cloud.parser.standard.BooleanParser.booleanParser
import org.incendo.cloud.parser.standard.StringParser.greedyStringParser
import org.incendo.cloud.parser.standard.StringParser.stringParser
import org.incendo.cloud.suggestion.SuggestionProvider

class InstanceCommand {

    @Subscribe
    fun handle(event: CommandsRegistrationEvent) {
        val controller = event.controller
        val commandManager = event.commandManager

        commandManager.buildAndRegister("instances") {
            literal("list")

            handler { context ->
                context.sender().sendMessage("There are currently ${controller.instanceService.servers().size} servers online")
            }
        }

        commandManager.buildAndRegister("instance") {
            required("instance", stringParser()) {
                suggestionProvider = SuggestionProvider.blockingStrings { context, input ->
                    controller.instanceService.instances().map { it.id.name }
                }
            }
            literal("execute")
            required("command", greedyStringParser())

            handler { context ->
                val instanceName: String = context["instance"]
                val command: String = context["command"]

                val instance = controller.instanceService.instance(instanceName) ?: run {
                    context.sender().sendMessage("Unknown instance '$instanceName'")
                    return@handler
                }

                instance.process.executeCommand(command)
                context.sender().sendMessage("Command executed")
            }
        }

        commandManager.buildAndRegister("instance") {
            required("instance", stringParser()) {
                suggestionProvider = SuggestionProvider.blockingStrings { context, input ->
                    controller.instanceService.instances().map { it.id.name }
                }
            }
            literal("logs")
            optional("value", booleanParser()) {}

            handler { context ->
                val instanceName: String = context["instance"]

                val instance = controller.instanceService.instance(instanceName) ?: run {
                    context.sender().sendMessage("Unknown instance '$instanceName'")
                    return@handler
                }

                val value: Boolean = context.getOrNull("value") ?: !instance.process.logOutput
                instance.process.logOutput = value
            }
        }

        commandManager.buildAndRegister("instance") {
            required("instance", stringParser()) {
                suggestionProvider = SuggestionProvider.blockingStrings { context, input ->
                    controller.instanceService.instances().map { it.id.name }
                }
            }
            literal("start")

            handler { context ->
                val instanceName: String = context["instance"]

                val instance = controller.instanceService.instance(instanceName) ?: run {
                    context.sender().sendMessage("Unknown instance '$instanceName'")
                    return@handler
                }

                if (instance.process.alive) {
                    context.sender().sendMessage("Instance is already started")
                    return@handler
                }

                instance.process.start()
            }
        }

        commandManager.buildAndRegister("instance") {
            required("instance", stringParser()) {
                suggestionProvider = SuggestionProvider.blockingStrings { context, input ->
                    controller.instanceService.instances().map { it.id.name }
                }
            }
            literal("stop")

            handler { context ->
                val instanceName: String = context["instance"]

                val instance = controller.instanceService.instance(instanceName) ?: run {
                    context.sender().sendMessage("Unknown instance '$instanceName'")
                    return@handler
                }

                if (!instance.process.alive) {
                    context.sender().sendMessage("Instance is already stopped")
                    return@handler
                }

                instance.process.stop()
            }
        }

        commandManager.buildAndRegister("instance") {
            required("instance", stringParser()) {
                suggestionProvider = SuggestionProvider.blockingStrings { context, input ->
                    controller.instanceService.instances().map { it.id.name }
                }
            }
            literal("kill")

            handler { context ->
                val instanceName: String = context["instance"]

                val instance = controller.instanceService.instance(instanceName) ?: run {
                    context.sender().sendMessage("Unknown instance '$instanceName'")
                    return@handler
                }

                if (!instance.process.alive) {
                    context.sender().sendMessage("Instance is already stopped")
                    return@handler
                }

                instance.process.forceStop()
                context.sender().sendMessage("Instance killed")
            }
        }

        commandManager.buildAndRegister("instance") {
            required("instance", stringParser()) {
                suggestionProvider = SuggestionProvider.blockingStrings { context, input ->
                    controller.instanceService.instances().map { it.id.name }
                }
            }
            literal("info")

            handler { context ->
                val instanceName: String = context["instance"]

                val instance = controller.instanceService.instance(instanceName) ?: run {
                    context.sender().sendMessage("Unknown instance '$instanceName'")
                    return@handler
                }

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
