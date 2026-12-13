package net.voxelpi.voxcloud.controller.command.command

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import net.voxelpi.event.annotation.Subscribe
import net.voxelpi.voxcloud.cloud.api.instance.InstanceLifecycleState
import net.voxelpi.voxcloud.controller.command.CloudCommandManager
import net.voxelpi.voxcloud.controller.command.CommandsRegistrationEvent
import org.incendo.cloud.kotlin.extension.buildAndRegister

class ProxyCommand {

    @Subscribe
    fun handle(event: CommandsRegistrationEvent) {
        val application = event.application
        val commandManager = event.commandManager

        commandManager.buildAndRegister("proxy") {
            handler { context ->
                val instanceService = context[CloudCommandManager.INSTANCE_SERVICE_KEY]

                // Check for a controller proxy.
                instanceService.proxy()?.let { proxy ->
                    context.sender().sendMessage("Proxy '${proxy.name}' (${proxy.id.uniqueId}) is registered")
                    return@handler
                }

                // Check for an external proxy.
                instanceService.externalProxyId()?.let { proxy ->
                    context.sender().sendMessage("An external proxy '${proxy.name}' (${proxy.uniqueId}) is registered")
                    return@handler
                }

                context.sender().sendMessage("There is currently no registered proxy")
            }
        }

        commandManager.buildAndRegister("proxy") {
            literal("create")

            flag("offline", aliases = arrayOf("o"))

            handler { context ->
                val instanceService = context[CloudCommandManager.INSTANCE_SERVICE_KEY]

                val offline = context.flags().isPresent("offline")

                if (instanceService.proxy() != null) {
                    context.sender().sendMessage("There is already a registered proxy.")
                    return@handler
                }

                if (instanceService.externalProxyId() != null) {
                    context.sender().sendMessage("There is already an external proxy.")
                    return@handler
                }

                val proxy = runBlocking { instanceService.createProxy() }
                    .getOrElse { exception ->
                        context.sender().sendMessage("Failed to create proxy. ${exception.message}")
                        return@handler
                    }
                context.sender().sendMessage("Created proxy '${proxy.id}' (${proxy.id.uniqueId})")
                proxy.prepare().getOrElse {
                    context.sender().sendMessage("Failed to prepare proxy ${proxy.id}: ${it::class.simpleName} ${it.message ?: ""}")
                    return@handler
                }
                if (!offline) {
                    proxy.start().onFailure {
                        context.sender().sendMessage("Failed to start proxy. ${it.message}")
                    }
                }
            }
        }

        commandManager.buildAndRegister("proxy") {
            literal("start")

            handler { context ->
                val instanceService = context[CloudCommandManager.INSTANCE_SERVICE_KEY]

                val proxy = instanceService.proxy()
                if (proxy == null) {
                    context.sender().sendMessage("There is currently no registered proxy")
                    return@handler
                }

                if (proxy.lifecycleState != InstanceLifecycleState.STOPPED) {
                    context.sender().sendMessage("Proxy '${proxy.name}' is already started")
                    return@handler
                }

                proxy.start().onFailure {
                    context.sender().sendMessage("Failed to start proxy. ${it.message}")
                }
            }
        }

        commandManager.buildAndRegister("proxy") {
            literal("stop")

            handler { context ->
                val instanceService = context[CloudCommandManager.INSTANCE_SERVICE_KEY]

                val proxy = instanceService.proxy()
                if (proxy == null) {
                    context.sender().sendMessage("There is currently no registered proxy")
                    return@handler
                }

                if (proxy.lifecycleState != InstanceLifecycleState.STARTED && proxy.lifecycleState != InstanceLifecycleState.STARTING) {
                    context.sender().sendMessage("Proxy '${proxy.name}' is already stopped")
                    return@handler
                }

                proxy.stop().onFailure {
                    context.sender().sendMessage("Failed to stop proxy. ${it.message}")
                }
            }
        }

        commandManager.buildAndRegister("proxy") {
            literal("delete")

            handler { context ->
                val instanceService = context[CloudCommandManager.INSTANCE_SERVICE_KEY]

                val proxy = instanceService.proxy()
                if (proxy == null) {
                    context.sender().sendMessage("There is currently no registered proxy")
                    return@handler
                }

                application.coroutineScope.launch(Dispatchers.IO) {
                    proxy.delete().onFailure {
                        context.sender().sendMessage("Failed to delete proxy. ${it.message}")
                    }
                }
            }
        }

        commandManager.buildAndRegister("proxy") {
            literal("info")

            handler { context ->
                val cloud = context[CloudCommandManager.CLOUD_KEY]

                val proxyEntity = cloud.instanceService.proxy()
                if (proxyEntity == null) {
                    context.sender().sendMessage("There is currently no registered proxy")
                    return@handler
                }

                val proxy = runBlocking { proxyEntity.proxyState() }

                val propertiesMessage = proxy.properties.data.toList().joinToString("\n") { "  - ${it.first}: ${it.second}" }
                val tagsMessage = proxy.tags.data.sortedBy { it.asString() }.joinToString("\n") { "  - $it" }

                val message = "Info about proxy ${proxyEntity.id}\nId: ${proxyEntity.id.qualifier}\nProperties: [${proxy.properties.size}]\n$propertiesMessage\nTags: [${proxy.tags.size}]\n$tagsMessage"

                context.sender().sendMessage(message)
            }
        }
    }
}
