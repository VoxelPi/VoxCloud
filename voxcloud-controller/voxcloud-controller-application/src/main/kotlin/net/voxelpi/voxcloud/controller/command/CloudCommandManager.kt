package net.voxelpi.voxcloud.controller.command

import net.kyori.adventure.text.Component
import net.voxelpi.event.post
import net.voxelpi.voxcloud.controller.ControllerImpl
import net.voxelpi.voxcloud.controller.api.Controller
import net.voxelpi.voxcloud.controller.command.command.ClearCommand
import net.voxelpi.voxcloud.controller.command.command.EntityCommand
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
import net.voxelpi.voxcloud.controller.command.parser.CloudEntityCategoryParser
import net.voxelpi.voxcloud.controller.command.parser.CloudEntityParser
import org.incendo.cloud.CommandManager
import org.incendo.cloud.caption.Caption
import org.incendo.cloud.caption.CaptionProvider
import org.incendo.cloud.exception.ArgumentParseException
import org.incendo.cloud.execution.ExecutionCoordinator
import org.incendo.cloud.internal.CommandRegistrationHandler
import org.incendo.cloud.key.CloudKey
import org.incendo.cloud.kotlin.extension.cloudKey
import org.incendo.cloud.kotlin.extension.registerHandler
import kotlin.reflect.full.createInstance

class CloudCommandManager(
    private val controller: ControllerImpl,
) : CommandManager<CloudCommandSender>(
        ExecutionCoordinator.simpleCoordinator(),
        CommandRegistrationHandler.nullCommandRegistrationHandler(),
    ) {

    private val eventScope = controller.eventScope.createSubScope()

    init {
        // Register captions.
        captionRegistry().registerProvider(
            CaptionProvider.constantProvider<CloudCommandSender>()
                .putCaption(ARGUMENT_PARES_FAILURE_CLOUD_ENTITY_CATEGORY, "Unknown cloud entity category '<input>'")
                .putCaption(ARGUMENT_PARES_FAILURE_CLOUD_ENTITY, "Unknown <category> '<input>'")
                .putCaption(ARGUMENT_PARES_FAILURE_CLOUD_ID, "Invalid cloud id '<input>'")
                .build()
        )

        // Register exception handler.
        exceptionController().apply {
            registerHandler<CloudCommandSender, ArgumentParseException> { context ->
                val sender = context.context().sender()

                when (val cause = context.exception().cause) {
                    is CloudEntityCategoryParser.CloudEntityCategoryParseException -> {
                        sender.sendMessage("Unknown entity category '${cause.input}'")
                    }
                    is CloudEntityParser.CloudEntityParseException -> {
                        sender.sendMessage("Unknown ${cause.category} '${cause.input}'")
                    }
                    else -> {
                        sender.sendMessage(Component.text(context.exception().localizedMessage))
                    }
                }
            }
        }

        // Register command preprocessor.
        registerCommandPreProcessor { context ->
            context.commandContext().store(CONTROLLER_KEY, ControllerImpl)
        }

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
        registerCommand<EntityCommand>()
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

    companion object {
        val CONTROLLER_KEY: CloudKey<Controller> = cloudKey("controller")

        val ARGUMENT_PARES_FAILURE_CLOUD_ID = Caption.of("argument.parse.failure.cloud_id")
        val ARGUMENT_PARES_FAILURE_CLOUD_ENTITY = Caption.of("argument.parse.failure.cloud_entity")
        val ARGUMENT_PARES_FAILURE_CLOUD_ENTITY_CATEGORY = Caption.of("argument.parse.failure.cloud_entity_category")
    }
}
