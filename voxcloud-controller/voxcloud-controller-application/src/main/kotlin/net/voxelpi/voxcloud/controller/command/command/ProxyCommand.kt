package net.voxelpi.voxcloud.controller.command.command

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import net.voxelpi.event.annotation.Subscribe
import net.voxelpi.voxcloud.cloud.api.instance.InstanceLifecycleState
import net.voxelpi.voxcloud.controller.command.CommandsRegistrationEvent
import org.incendo.cloud.kotlin.extension.buildAndRegister

class ProxyCommand {

    @Subscribe
    fun handle(event: CommandsRegistrationEvent) {
        val controller = event.controller
        val commandManager = event.commandManager

        commandManager.buildAndRegister("proxy") {
            handler { context ->
                val proxy = controller.instanceService.proxy()
                if (proxy == null) {
                    context.sender().sendMessage("There is currently no registered proxy server")
                    return@handler
                }
                context.sender().sendMessage("Proxy '${proxy.name}' (${proxy.id.uniqueId}) is registered")
            }
        }

        commandManager.buildAndRegister("proxy") {
            literal("create")

            flag("offline", aliases = arrayOf("o"))

            handler { context ->
                val offline = context.flags().isPresent("offline")

                if (controller.instanceService.proxy() != null) {
                    context.sender().sendMessage("There is already a registered proxy.")
                    return@handler
                }

                val proxy = controller.instanceService.createProxy().getOrElse { exception ->
                    context.sender().sendMessage("Failed to create proxy. ${exception.message}")
                    return@handler
                }
                proxy.prepare()
                if (!offline) {
                    proxy.start()
                }
                context.sender().sendMessage("Created proxy '${proxy.id}' (${proxy.id.uniqueId})")
            }
        }

        commandManager.buildAndRegister("proxy") {
            literal("start")

            handler { context ->
                val proxy = controller.instanceService.proxy()
                if (proxy == null) {
                    context.sender().sendMessage("There is currently no registered proxy server")
                    return@handler
                }

                if (proxy.lifecycleState != InstanceLifecycleState.STOPPED) {
                    context.sender().sendMessage("Proxy '${proxy.name}' is already started")
                    return@handler
                }

                proxy.start()
            }
        }

        commandManager.buildAndRegister("proxy") {
            literal("stop")

            handler { context ->
                val proxy = controller.instanceService.proxy()
                if (proxy == null) {
                    context.sender().sendMessage("There is currently no registered proxy server")
                    return@handler
                }

                if (proxy.lifecycleState != InstanceLifecycleState.STARTED && proxy.lifecycleState != InstanceLifecycleState.STARTING) {
                    context.sender().sendMessage("Proxy '${proxy.name}' is already stopped")
                    return@handler
                }

                proxy.stop()
            }
        }

        commandManager.buildAndRegister("proxy") {
            literal("delete")

            handler { context ->
                val proxy = controller.instanceService.proxy()
                if (proxy == null) {
                    context.sender().sendMessage("There is currently no registered proxy server")
                    return@handler
                }

                controller.coroutineScope.launch(Dispatchers.IO) {
                    if (proxy.lifecycleState == InstanceLifecycleState.STARTED || proxy.lifecycleState == InstanceLifecycleState.STARTING) {
                        proxy.stop()
                    }
                    proxy.delete()
                }
            }
        }
    }
}
