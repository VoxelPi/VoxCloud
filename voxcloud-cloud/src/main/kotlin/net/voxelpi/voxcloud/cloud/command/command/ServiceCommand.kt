package net.voxelpi.voxcloud.cloud.command.command

import net.voxelpi.event.annotation.Subscribe
import net.voxelpi.voxcloud.cloud.command.CommandsRegistrationEvent
import org.incendo.cloud.kotlin.extension.buildAndRegister
import org.incendo.cloud.kotlin.extension.getOrNull
import org.incendo.cloud.kotlin.extension.suggestionProvider
import org.incendo.cloud.parser.standard.BooleanParser.booleanParser
import org.incendo.cloud.parser.standard.StringParser.greedyStringParser
import org.incendo.cloud.parser.standard.StringParser.stringParser
import org.incendo.cloud.suggestion.SuggestionProvider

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

        commandManager.buildAndRegister("service") {
            required("service", stringParser()) {
                suggestionProvider = SuggestionProvider.blockingStrings { context, input ->
                    cloud.serviceService.services().map { it.serviceId.name }
                }
            }
            literal("execute")
            required("command", greedyStringParser())

            handler { context ->
                val serviceName: String = context["service"]
                val command: String = context["command"]

                val service = cloud.serviceService.serviceWithName(serviceName) ?: run {
                    context.sender().sendMessage("Unknown service '$serviceName'")
                    return@handler
                }

                service.process.executeCommand(command)
                context.sender().sendMessage("Command executed")
            }
        }

        commandManager.buildAndRegister("service") {
            required("service", stringParser()) {
                suggestionProvider = SuggestionProvider.blockingStrings { context, input ->
                    cloud.serviceService.services().map { it.serviceId.name }
                }
            }
            literal("logs")
            optional("value", booleanParser()) {}

            handler { context ->
                val serviceName: String = context["service"]

                val service = cloud.serviceService.serviceWithName(serviceName) ?: run {
                    context.sender().sendMessage("Unknown service '$serviceName'")
                    return@handler
                }

                val value: Boolean = context.getOrNull("value") ?: !service.process.logOutput
                service.process.logOutput = value
            }
        }

        commandManager.buildAndRegister("service") {
            required("service", stringParser()) {
                suggestionProvider = SuggestionProvider.blockingStrings { context, input ->
                    cloud.serviceService.services().map { it.serviceId.name }
                }
            }
            literal("start")

            handler { context ->
                val serviceName: String = context["service"]

                val service = cloud.serviceService.serviceWithName(serviceName) ?: run {
                    context.sender().sendMessage("Unknown service '$serviceName'")
                    return@handler
                }

                if (service.process.alive) {
                    context.sender().sendMessage("Service is already started")
                    return@handler
                }

                service.process.start()
                context.sender().sendMessage("Service started")
            }
        }

        commandManager.buildAndRegister("service") {
            required("service", stringParser()) {
                suggestionProvider = SuggestionProvider.blockingStrings { context, input ->
                    cloud.serviceService.services().map { it.serviceId.name }
                }
            }
            literal("stop")

            handler { context ->
                val serviceName: String = context["service"]

                val service = cloud.serviceService.serviceWithName(serviceName) ?: run {
                    context.sender().sendMessage("Unknown service '$serviceName'")
                    return@handler
                }

                if (!service.process.alive) {
                    context.sender().sendMessage("Service is already stopped")
                    return@handler
                }

                service.process.stop()
                context.sender().sendMessage("Service stopped")
            }
        }

        commandManager.buildAndRegister("service") {
            required("service", stringParser()) {
                suggestionProvider = SuggestionProvider.blockingStrings { context, input ->
                    cloud.serviceService.services().map { it.serviceId.name }
                }
            }
            literal("kill")

            handler { context ->
                val serviceName: String = context["service"]

                val service = cloud.serviceService.serviceWithName(serviceName) ?: run {
                    context.sender().sendMessage("Unknown service '$serviceName'")
                    return@handler
                }

                if (!service.process.alive) {
                    context.sender().sendMessage("Service is already stopped")
                    return@handler
                }

                service.process.forceStop()
                context.sender().sendMessage("Service killed")
            }
        }
    }
}
