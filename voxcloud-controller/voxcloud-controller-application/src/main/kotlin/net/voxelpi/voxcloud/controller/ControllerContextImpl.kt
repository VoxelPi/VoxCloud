package net.voxelpi.voxcloud.controller

import io.github.oshai.kotlinlogging.KLogger
import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.CoroutineScope
import net.voxelpi.event.EventScope
import net.voxelpi.event.eventScope
import net.voxelpi.event.on
import net.voxelpi.voxcloud.cloud.CloudContextImpl
import net.voxelpi.voxcloud.cloud.api.controller.ControllerTags
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityCategories
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntitySubscription
import net.voxelpi.voxcloud.cloud.api.entity.property.state.MutablePropertyMapState
import net.voxelpi.voxcloud.cloud.api.entity.tag.state.MutableTagSetState
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.controller.ControllerApplication.cloud
import net.voxelpi.voxcloud.controller.api.ControllerContext
import net.voxelpi.voxcloud.controller.api.event.instance.InstanceLifecycleChangeEvent
import net.voxelpi.voxcloud.controller.api.event.instance.InstancePropertyMapUpdateEvent
import net.voxelpi.voxcloud.controller.api.event.instance.InstanceTagSetUpdateEvent
import net.voxelpi.voxcloud.controller.api.event.instance.proxy.ProxyRegisterEvent
import net.voxelpi.voxcloud.controller.api.event.instance.proxy.ProxyUnregisterEvent
import net.voxelpi.voxcloud.controller.api.event.instance.server.ServerRegisterEvent
import net.voxelpi.voxcloud.controller.api.event.instance.server.ServerUnregisterEvent
import net.voxelpi.voxcloud.controller.api.event.player.PlayerJoinNetworkEvent
import net.voxelpi.voxcloud.controller.api.event.player.PlayerLeaveNetworkEvent
import net.voxelpi.voxcloud.controller.api.event.player.PlayerPropertyMapUpdateEvent
import net.voxelpi.voxcloud.controller.api.event.player.PlayerTagSetUpdateEvent
import net.voxelpi.voxcloud.controller.api.link.ControllerCloudLink
import net.voxelpi.voxcloud.controller.artifact.ArtifactServiceImpl
import net.voxelpi.voxcloud.controller.instance.ControllerInstanceServiceImpl
import net.voxelpi.voxcloud.controller.instance.ControllerInstanceTemplateService
import net.voxelpi.voxcloud.controller.player.ControllerPlayerServiceImpl
import kotlin.system.exitProcess

class ControllerContextImpl(
    private val application: ControllerApplication,
    cloud: CloudContextImpl,
    val config: ControllerConfig,
    link: ControllerCloudLink,
    workspace: ControllerWorkspace,
    override val coroutineScope: CoroutineScope,
) : ControllerContext {

    override val eventScope: EventScope = eventScope().also {
        registerConsoleEventLoggers(it)
    }

    override val artifactService: ArtifactServiceImpl = ArtifactServiceImpl(
        configDirectory = workspace.artifactConfigDirectory,
        dataDirectory = workspace.artifactsDataDirectory,
    )

    override val playerService: ControllerPlayerServiceImpl = ControllerPlayerServiceImpl(this, cloud.entityService, eventScope.createSubScope())

    val instanceTemplateService = ControllerInstanceTemplateService(workspace.templatesDirectory)

    override val instanceService: ControllerInstanceServiceImpl = ControllerInstanceServiceImpl(
        application,
        eventScope,
        link,
        instanceTemplateService,
        workspace.persistentInstancesDirectory,
        workspace.tempInstancesDirectory,
    )

    override lateinit var entity: CloudEntitySubscription
        private set

    suspend fun init(safeMode: Boolean): Result<Unit> = runCatching {
        // Create the controller entity.
        val initialProperties = MutablePropertyMapState().apply {}
        val initialTags = MutableTagSetState().apply {
            add(ControllerTags.CONTROLLER)
        }
        entity = cloud.entityService.createEntity(CloudEntityCategories.CONTROLLER, ControllerApplication.id, initialProperties, initialTags).getOrElse {
            application.logger.error(it) { "Failed to create controller cloud entity" }
            exitProcess(1)
        }

        playerService.init().getOrThrow()

        // Load artifact service.
        artifactService.load()

        instanceTemplateService.load()
        instanceService.init(safeMode)
    }

    suspend fun cleanup(): Boolean {
        // Cleanup instances.
        val stopped = instanceService.cleanup()

        // Destroy the controller entity.
        entity.destroy()

        return stopped
    }

    /**
     * Registers event loggers for the console.
     */
    private fun registerConsoleEventLoggers(eventScope: EventScope) {
        // Important instance events.
        eventScope.on { (val instance, val newLifecycleState): InstanceLifecycleChangeEvent ->
            logger.info {
                val label = if (instance.platform is InstancePlatform.Proxy) "Proxy" else "Server '${instance.id.name}'"
                "$label is now ${newLifecycleState.id}"
            }
        }
        eventScope.on<ProxyRegisterEvent> { event ->
            logger.info { "Created proxy '${event.proxy.name}' (${event.proxy.uniqueId})" }
        }
        eventScope.on<ProxyUnregisterEvent> { event ->
            logger.info { "Removed proxy '${event.proxy.name}' (${event.proxy.uniqueId})" }
        }
        eventScope.on<ServerRegisterEvent> { event ->
            logger.info { "Created server '${event.server.name}' (${event.server.uniqueId})" }
        }
        eventScope.on<ServerUnregisterEvent> { event ->
            logger.info { "Removed server '${event.server.name}' (${event.server.uniqueId})" }
        }
        eventScope.on<InstancePropertyMapUpdateEvent> { (val instance, val newPropertyMap) ->
            logger.trace { "Instance '${instance.name}' has updated properties: $newPropertyMap" }
        }
        eventScope.on<InstanceTagSetUpdateEvent> { (val instance, val newTagSet) ->
            logger.trace { "Instance '${instance.name}' has updated tags: $newTagSet" }
        }

        // Important player events.
        eventScope.on<PlayerJoinNetworkEvent> { event ->
            logger.info { "Player '${event.player.name}' (${event.player.uniqueId}) joined the network" }
        }
        eventScope.on<PlayerLeaveNetworkEvent> { event ->
            logger.info { "Player '${event.player.name}' (${event.player.uniqueId}) left the network" }
        }
        eventScope.on<PlayerPropertyMapUpdateEvent> { (val player, val newPropertyMap) ->
            logger.trace { "Player '${player.name}' has updated properties: $newPropertyMap" }
        }
        eventScope.on<PlayerTagSetUpdateEvent> { (val player, val newTagSet) ->
            logger.trace { "Player '${player.name}' has updated tags: $newTagSet" }
        }
    }

    companion {
        private val logger: KLogger = KotlinLogging.logger {}
    }
}
