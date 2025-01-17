package net.voxelpi.voxcloud.controller.command

import net.voxelpi.event.post
import net.voxelpi.voxcloud.controller.CloudControllerImpl
import net.voxelpi.voxcloud.controller.command.command.ArtifactCommand
import net.voxelpi.voxcloud.controller.command.command.ClearCommand
import net.voxelpi.voxcloud.controller.command.command.InstanceCommand
import net.voxelpi.voxcloud.controller.command.command.StopCommand
import org.incendo.cloud.CommandManager
import org.incendo.cloud.execution.ExecutionCoordinator
import org.incendo.cloud.internal.CommandRegistrationHandler
import kotlin.reflect.full.createInstance

class CloudCommandManager(
    private val controller: CloudControllerImpl,
) : CommandManager<CloudCommandSender>(
        ExecutionCoordinator.simpleCoordinator(),
        CommandRegistrationHandler.nullCommandRegistrationHandler(),
    ) {

    private val eventScope = controller.eventScope.createSubScope()

    init {
        // Register all commands.
        registerCommands()

        // Post registration event.
        eventScope.post(CommandsRegistrationEvent(controller, this))
    }

    override fun hasPermission(sender: CloudCommandSender, permission: String): Boolean {
        return true
    }

    private fun registerCommands() {
        // Register command classes.
        registerCommand<ArtifactCommand>()
        registerCommand<ClearCommand>()
        registerCommand<InstanceCommand>()
        registerCommand<StopCommand>()
    }

    private inline fun <reified C : Any> registerCommand() {
        val instance = C::class.createInstance()
        eventScope.registerAnnotated(instance)
    }
}
