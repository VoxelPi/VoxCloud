package net.voxelpi.voxcloud.controller.command.command

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import net.voxelpi.event.annotation.Subscribe
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.instance.InstanceLifecycleState
import net.voxelpi.voxcloud.controller.api.instance.server.ControllerServerTemplate
import net.voxelpi.voxcloud.controller.command.CommandsRegistrationEvent
import net.voxelpi.voxcloud.controller.instance.server.ControllerServerImpl
import org.incendo.cloud.kotlin.extension.argumentDescription
import org.incendo.cloud.kotlin.extension.buildAndRegister
import org.incendo.cloud.kotlin.extension.suggestionProvider
import org.incendo.cloud.parser.standard.IntegerParser.integerParser
import org.incendo.cloud.parser.standard.StringParser.stringParser
import org.incendo.cloud.suggestion.SuggestionProvider
import kotlin.jvm.optionals.getOrNull

class ServerCommand {

    @Subscribe
    fun handle(event: CommandsRegistrationEvent) {
        val controller = event.controller
        val commandManager = event.commandManager

        commandManager.buildAndRegister("servers") {
            handler { context ->
                context.sender().sendMessage("There are currently ${controller.instanceService.serverCount()} servers online: [${controller.instanceService.servers().joinToString(", ") { it.name }}]")
            }
        }

        commandManager.buildAndRegister("servers") {
            literal("list")

            handler { context ->
                context.sender().sendMessage("There are currently ${controller.instanceService.serverCount()} servers online: [${controller.instanceService.servers().joinToString(", ") { it.name }}]")
            }
        }

        commandManager.buildAndRegister("servers") {
            literal("create")
            required("template", stringParser()) {
                suggestionProvider = SuggestionProvider.blockingStrings { _, _ ->
                    controller.instanceTemplateService.serverTemplates().map(ControllerServerTemplate::id)
                }
            }

            flag("count", arrayOf("c"), argumentDescription("How many servers should be created"), integerParser(1))
            flag("name", arrayOf("n"), argumentDescription("The name of the server"), stringParser())
            flag("offline", arrayOf("o"), argumentDescription("Don't start the server"))

            handler { context ->
                val templateId: String = context["template"]

                val count: Int? = context.flags().getValue<Int>("count").getOrNull()
                val requestedName: String? = context.flags().getValue<String?>("name").getOrNull()
                val offline = context.flags().isPresent("offline")

                // Get the server template.
                val template = controller.instanceTemplateService.serverTemplate(templateId)
                if (template == null) {
                    context.sender().sendMessage("There is no server template with the id '${templateId}' registered")
                    return@handler
                }

                // Get the name.
                val serverIds = if (count == null) {
                    if (requestedName != null) {
                        listOf(CloudId.create(requestedName))
                    } else {
                        listOf(CloudId.create(template.id, controller.instanceService.nextServerTemplateIndex(templateId)))
                    }
                } else {
                    val name = requestedName ?: template.id
                    controller.instanceService.nextServerTemplateIndices(name, count).map { CloudId.create(name, it) }
                }

                for (serverId in serverIds) {
                    if (controller.instanceService.server(serverId.name) != null) {
                        context.sender().sendMessage("There is already a registered server with the name '${serverId.name}'")
                        return@handler
                    }

                    val server = runBlocking { controller.instanceService.createServer(template.createConfig(serverId)) }
                        .getOrElse { exception ->
                            context.sender().sendMessage("Failed to create server '$serverId'. ${exception.message}")
                            return@handler
                        }
                    context.sender().sendMessage("Created server '${server.id}' (${server.id.uniqueId})")
                    server.prepare().getOrElse {
                        context.sender().sendMessage("Failed to prepare server ${server.id}: ${it::class.simpleName} ${it.message ?: ""}")
                    }
                    if (!offline) {
                        server.start()
                    }
                }
            }
        }

        commandManager.buildAndRegister("server") {
            required("server", stringParser()) {
                suggestionProvider = SuggestionProvider.blockingStrings { context, input ->
                    controller.instanceService.servers().map(ControllerServerImpl::name)
                }
            }
            literal("start")

            handler { context ->
                val serverName: String = context["server"]

                val server = controller.instanceService.server(serverName)
                if (server == null) {
                    context.sender().sendMessage("There is currently no registered server '$serverName'")
                    return@handler
                }

                if (server.lifecycleState != InstanceLifecycleState.STOPPED) {
                    context.sender().sendMessage("Server '${server.name}' is already started")
                    return@handler
                }

                server.start()
            }
        }

        commandManager.buildAndRegister("server") {
            required("server", stringParser()) {
                suggestionProvider = SuggestionProvider.blockingStrings { context, input ->
                    controller.instanceService.servers().map(ControllerServerImpl::name)
                }
            }
            literal("stop")

            handler { context ->
                val serverName: String = context["server"]

                val server = controller.instanceService.server(serverName)
                if (server == null) {
                    context.sender().sendMessage("There is currently no registered server '$serverName'")
                    return@handler
                }

                if (server.lifecycleState != InstanceLifecycleState.STARTED && server.lifecycleState != InstanceLifecycleState.STARTING) {
                    context.sender().sendMessage("Server '${server.name}' is already stopped")
                    return@handler
                }

                server.stop()
            }
        }

        commandManager.buildAndRegister("server") {
            required("server", stringParser()) {
                suggestionProvider = SuggestionProvider.blockingStrings { context, input ->
                    controller.instanceService.servers().map(ControllerServerImpl::name)
                }
            }
            literal("delete")

            handler { context ->
                val serverName: String = context["server"]

                val server = controller.instanceService.server(serverName)
                if (server == null) {
                    context.sender().sendMessage("There is currently no registered server '$serverName'")
                    return@handler
                }

                controller.coroutineScope.launch(Dispatchers.IO) {
                    if (server.lifecycleState == InstanceLifecycleState.STARTED || server.lifecycleState == InstanceLifecycleState.STARTING) {
                        server.stop()
                    }
                    server.delete()
                }
            }
        }

        commandManager.buildAndRegister("server") {
            required("server", stringParser()) {
                suggestionProvider = SuggestionProvider.blockingStrings { context, input ->
                    controller.instanceService.servers().map(ControllerServerImpl::name)
                }
            }
            literal("info")

            handler { context ->
                val serverName: String = context["server"]

                val server = controller.instanceService.server(serverName) ?: run {
                    context.sender().sendMessage("There is currently no registered server '$serverName'")
                    return@handler
                }

                val propertiesState = server.properties.state()
                val propertiesMessage = propertiesState.data.toList().joinToString("\n") { "  - ${it.first}: ${it.second}" }

                val tagsState = server.tags.state()
                val tagsMessage = tagsState.data.sortedBy { it.asString() }.joinToString("\n") { "  - $it" }

                val message = "Info about server ${server.id}\nId: ${server.id.qualifier}\nProperties: [${propertiesState.data.size}]\n$propertiesMessage\nTags: [${tagsState.data.size}]\n$tagsMessage"

                context.sender().sendMessage(message)
            }
        }
    }
}
