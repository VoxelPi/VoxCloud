package net.voxelpi.voxcloud.controller.command

import net.kyori.adventure.text.Component
import net.voxelpi.event.post
import net.voxelpi.voxcloud.cloud.CloudContextImpl
import net.voxelpi.voxcloud.cloud.entity.CloudEntityServiceImpl
import net.voxelpi.voxcloud.controller.ControllerApplication
import net.voxelpi.voxcloud.controller.api.Controller
import net.voxelpi.voxcloud.controller.artifact.ArtifactServiceImpl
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
import net.voxelpi.voxcloud.controller.instance.ControllerInstanceServiceImpl
import net.voxelpi.voxcloud.controller.instance.ControllerInstanceTemplateService
import net.voxelpi.voxcloud.controller.player.ControllerPlayerServiceImpl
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
    private val application: ControllerApplication,
) : CommandManager<CloudCommandSender>(
        ExecutionCoordinator.simpleCoordinator(),
        CommandRegistrationHandler.nullCommandRegistrationHandler(),
    ) {

    private val eventScope = application.eventScope.createSubScope()

    init {
        // Register captions.
        captionRegistry().registerProvider(
            CaptionProvider.constantProvider<CloudCommandSender>()
                .putCaption(ARGUMENT_PARES_FAILURE_ARTIFACT, "Unknown artifact '<input>'")
                .putCaption(ARGUMENT_PARES_FAILURE_ARTIFACT_TAG, "Unknown tag '<input>' for artifact '<artifact>'")
                .putCaption(ARGUMENT_PARES_FAILURE_TYPED_ARTIFACT, "Unknown artifact '<input>' for type '<type>'")
                .putCaption(ARGUMENT_PARES_FAILURE_CLOUD_ENTITY_CATEGORY, "Unknown cloud entity category '<input>'")
                .putCaption(ARGUMENT_PARES_FAILURE_CLOUD_ENTITY, "Unknown <category> '<input>'")
                .putCaption(ARGUMENT_PARES_FAILURE_CLOUD_ID, "Invalid cloud id '<input>'")
                .putCaption(ARGUMENT_PARES_FAILURE_CLOUD_SERVER, "Unknown server '<input>'")
                .putCaption(ARGUMENT_PARES_FAILURE_CONTROLLER_INSTANCE, "Unknown instance '<input>'")
                .putCaption(ARGUMENT_PARES_FAILURE_CONTROLLER_SERVER, "Unknown server '<input>'")
                .putCaption(ARGUMENT_PARES_FAILURE_CONTROLLER_SERVER_TEMPLATE, "Unknown server template '<input>'")
                .putCaption(ARGUMENT_PARES_FAILURE_CONTROLLER_PLAYER, "Unknown player '<input>'")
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
            context.commandContext().apply {
                store(ARTIFACT_SERVICE_KEY, ControllerApplication.controller.artifactService)
                store(CLOUD_KEY, ControllerApplication.cloud)
                store(CONTROLLER_KEY, ControllerApplication)
                store(ENTITY_SERVICE_KEY, ControllerApplication.cloud.entityService)
                store(INSTANCE_SERVICE_KEY, application.controller.instanceService)
                store(INSTANCE_TEMPLATE_SERVICE_KEY, application.controller.instanceTemplateService)
                store(PLAYER_SERVICE_KEY, application.controller.playerService)
            }
        }

        // Register all commands.
        registerCommands()

        // Post registration event.
        eventScope.post(CommandsRegistrationEvent(application, this))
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
        val ARTIFACT_SERVICE_KEY: CloudKey<ArtifactServiceImpl> = cloudKey("artifact_service")
        val CLOUD_KEY: CloudKey<CloudContextImpl> = cloudKey("cloud_context")
        val CONTROLLER_KEY: CloudKey<Controller> = cloudKey("controller")
        val ENTITY_SERVICE_KEY: CloudKey<CloudEntityServiceImpl> = cloudKey("entity_service")
        val INSTANCE_SERVICE_KEY: CloudKey<ControllerInstanceServiceImpl> = cloudKey("instance_service")
        val INSTANCE_TEMPLATE_SERVICE_KEY: CloudKey<ControllerInstanceTemplateService> = cloudKey("instance_template_service")
        val PLAYER_SERVICE_KEY: CloudKey<ControllerPlayerServiceImpl> = cloudKey("player_service")

        val ARGUMENT_PARES_FAILURE_CLOUD_ID = Caption.of("argument.parse.failure.cloud_id")
        val ARGUMENT_PARES_FAILURE_CLOUD_ENTITY = Caption.of("argument.parse.failure.cloud_entity")
        val ARGUMENT_PARES_FAILURE_CLOUD_ENTITY_CATEGORY = Caption.of("argument.parse.failure.cloud_entity_category")
        val ARGUMENT_PARES_FAILURE_CLOUD_SERVER = Caption.of("argument.parse.failure.cloud_server")
        val ARGUMENT_PARES_FAILURE_CONTROLLER_INSTANCE = Caption.of("argument.parse.failure.controller_instance")
        val ARGUMENT_PARES_FAILURE_CONTROLLER_SERVER = Caption.of("argument.parse.failure.controller_server")
        val ARGUMENT_PARES_FAILURE_CONTROLLER_SERVER_TEMPLATE = Caption.of("argument.parse.failure.controller_server_template")
        val ARGUMENT_PARES_FAILURE_CONTROLLER_PLAYER = Caption.of("argument.parse.failure.controller_proxy")
        val ARGUMENT_PARES_FAILURE_ARTIFACT = Caption.of("argument.parse.failure.artifact")
        val ARGUMENT_PARES_FAILURE_ARTIFACT_TAG = Caption.of("argument.parse.failure.artifact_tag")
        val ARGUMENT_PARES_FAILURE_TYPED_ARTIFACT = Caption.of("argument.parse.failure.typed_artifact")
    }
}
