package net.voxelpi.voxcloud.controller.command

import net.voxelpi.event.post
import net.voxelpi.voxcloud.controller.ControllerImpl
import net.voxelpi.voxcloud.controller.command.command.ClearCommand
import net.voxelpi.voxcloud.controller.command.command.InstanceCommand
import net.voxelpi.voxcloud.controller.command.command.PlayerCommand
import net.voxelpi.voxcloud.controller.command.command.ProxyCommand
import net.voxelpi.voxcloud.controller.command.command.ReloadCommand
import net.voxelpi.voxcloud.controller.command.command.ServerCommand
import net.voxelpi.voxcloud.controller.command.command.StopCommand
import net.voxelpi.voxcloud.controller.command.command.artifact.ArtifactCommand
import net.voxelpi.voxcloud.controller.command.command.artifact.FabricArtifactCommand
import net.voxelpi.voxcloud.controller.command.command.artifact.FillArtifactCommand
import net.voxelpi.voxcloud.controller.command.command.artifact.LocalArtifactCommand
import net.voxelpi.voxcloud.controller.command.command.artifact.ModrinthArtifactCommand
import org.incendo.cloud.CommandManager
import org.incendo.cloud.execution.ExecutionCoordinator
import org.incendo.cloud.internal.CommandRegistrationHandler
import kotlin.reflect.full.createInstance

class CloudCommandManager(
    private val controller: ControllerImpl,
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
        registerCommand<FabricArtifactCommand>()
        registerCommand<FillArtifactCommand>()
        registerCommand<LocalArtifactCommand>()
        registerCommand<ModrinthArtifactCommand>()

        registerCommand<ClearCommand>()
        registerCommand<InstanceCommand>()
        registerCommand<PlayerCommand>()
        registerCommand<ProxyCommand>()
        registerCommand<ReloadCommand>()
        registerCommand<ServerCommand>()
        registerCommand<StopCommand>()
    }

    private inline fun <reified C : Any> registerCommand() {
        val instance = C::class.createInstance()
        eventScope.registerAnnotated(instance)
    }
}
