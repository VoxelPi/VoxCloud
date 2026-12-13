package net.voxelpi.voxcloud.controller.command.command

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import net.voxelpi.event.annotation.Subscribe
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.instance.InstanceLifecycleState
import net.voxelpi.voxcloud.cloud.api.instance.server.AsyncCloudServer
import net.voxelpi.voxcloud.controller.api.instance.server.ControllerServerTemplate
import net.voxelpi.voxcloud.controller.command.CloudCommandManager
import net.voxelpi.voxcloud.controller.command.CommandsRegistrationEvent
import net.voxelpi.voxcloud.controller.command.parser.cloudServerParser
import net.voxelpi.voxcloud.controller.command.parser.serverParser
import net.voxelpi.voxcloud.controller.command.parser.serverTemplateParser
import net.voxelpi.voxcloud.controller.instance.server.ControllerServerImpl
import org.incendo.cloud.kotlin.extension.argumentDescription
import org.incendo.cloud.kotlin.extension.buildAndRegister
import org.incendo.cloud.parser.standard.IntegerParser.integerParser
import org.incendo.cloud.parser.standard.StringParser.stringParser
import kotlin.jvm.optionals.getOrNull

class ServerCommand {

    @Subscribe
    fun handle(event: CommandsRegistrationEvent) {
        val controller = event.application
        val commandManager = event.commandManager

        commandManager.buildAndRegister("server") {
            handler { context ->
                val instanceService = context[CloudCommandManager.INSTANCE_SERVICE_KEY]

                // List all controller servers.
                context.sender().sendMessage("There are currently ${instanceService.serverCount()} servers: ${instanceService.serverIds().joinToString(", ", transform = CloudId::name)}")

                // List all externals servers if any exist.
                val externalServers = instanceService.externalServerIds()
                if (externalServers.isNotEmpty()) {
                    context.sender().sendMessage("There are currently ${externalServers.size} external servers: ${externalServers.joinToString(", ", transform = CloudId::name)}")
                }
            }

            registerCopy("list") {}
        }

        commandManager.buildAndRegister("server") {
            literal("create")
            required("template", serverTemplateParser())

            flag("count", arrayOf("c"), argumentDescription("How many servers should be created"), integerParser(1))
            flag("name", arrayOf("n"), argumentDescription("The name of the server"), stringParser())
            flag("offline", arrayOf("o"), argumentDescription("Don't start the server"))

            handler { context ->
                val instanceService = context[CloudCommandManager.INSTANCE_SERVICE_KEY]
                val template: ControllerServerTemplate = context["template"]

                val count: Int? = context.flags().getValue<Int>("count").getOrNull()
                val requestedName: String? = context.flags().getValue<String>("name").getOrNull()
                context.flags()
                val offline = context.flags().isPresent("offline")

                // Get the name.
                val serverIds = if (count == null) {
                    if (requestedName != null) {
                        listOf(CloudId.create(requestedName))
                    } else {
                        listOf(CloudId.create(template.id, instanceService.nextServerTemplateIndex(template.id)))
                    }
                } else {
                    val name = requestedName ?: template.id
                    instanceService.nextServerTemplateIndices(name, count).map { CloudId.create(name, it) }
                }

                for (serverId in serverIds) {
                    if (instanceService.server(serverId.name) != null) {
                        context.sender().sendMessage("There is already a registered server with the name '${serverId.name}'")
                        return@handler
                    }

                    // Check for any external server with the same name.
                    if (instanceService.externalServerIds().any { it.name == serverId.name }) {
                        context.sender().sendMessage("There is already an external server with the name '${serverId.name}'")
                        return@handler
                    }

                    val server = runBlocking { instanceService.createServer(template.createConfig(serverId)) }
                        .getOrElse { exception ->
                            context.sender().sendMessage("Failed to create server '$serverId'. ${exception.message}")
                            return@handler
                        }
                    context.sender().sendMessage("Created server '${server.id}' (${server.id.uniqueId})")
                    server.prepare().getOrElse {
                        context.sender().sendMessage("Failed to prepare server ${server.id}: ${it::class.simpleName} ${it.message ?: ""}")
                        continue
                    }
                    if (!offline) {
                        server.start().onFailure {
                            context.sender().sendMessage("Failed to start server. ${it.message}")
                        }
                    }
                }
            }
        }

        commandManager.buildAndRegister("server") {
            literal("start")
            required("server", serverParser())

            handler { context ->
                val server: ControllerServerImpl = context["server"]

                if (server.lifecycleState != InstanceLifecycleState.STOPPED) {
                    context.sender().sendMessage("Server '${server.name}' is already started")
                    return@handler
                }

                server.start().onFailure {
                    context.sender().sendMessage("Failed to start server. ${it.message}")
                }
            }
        }

        commandManager.buildAndRegister("server") {
            literal("stop")
            required("server", serverParser())

            handler { context ->
                val server: ControllerServerImpl = context["server"]

                if (server.lifecycleState != InstanceLifecycleState.STARTED && server.lifecycleState != InstanceLifecycleState.STARTING) {
                    context.sender().sendMessage("Server '${server.name}' is already stopped")
                    return@handler
                }

                server.stop().onFailure {
                    context.sender().sendMessage("Failed to stop server. ${it.message}")
                }
            }
        }

        commandManager.buildAndRegister("server") {
            literal("delete")
            required("server", serverParser())

            handler { context ->
                val server: ControllerServerImpl = context["server"]

                controller.coroutineScope.launch(Dispatchers.IO) {
                    server.delete().onFailure {
                        context.sender().sendMessage("Failed to delete server. ${it.message}")
                    }
                }
            }
        }

        commandManager.buildAndRegister("server") {
            literal("info")
            required("server", cloudServerParser())

            handler { context ->
                val serverEntity: AsyncCloudServer = context["server"]
                val server = runBlocking { serverEntity.serverState() }

                val propertiesMessage = server.properties.data.toList().joinToString("\n") { "  - ${it.first}: ${it.second}" }
                val tagsMessage = server.tags.data.sortedBy { it.asString() }.joinToString("\n") { "  - $it" }

                val message = "Info about server ${server.id}\nId: ${server.id.qualifier}\nProperties: [${server.properties.size}]\n$propertiesMessage\nTags: [${server.tags.size}]\n$tagsMessage"

                context.sender().sendMessage(message)
            }
        }
    }
}
