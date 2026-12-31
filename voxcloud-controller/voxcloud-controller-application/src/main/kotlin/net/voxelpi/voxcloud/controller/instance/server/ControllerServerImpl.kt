package net.voxelpi.voxcloud.controller.instance.server

import net.voxelpi.event.EventScope
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityCategories
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityService
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntitySubscription
import net.voxelpi.voxcloud.cloud.api.instance.InstanceLifecycleState
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.cloud.api.instance.InstanceProperties
import net.voxelpi.voxcloud.cloud.api.instance.server.ServerProperties
import net.voxelpi.voxcloud.cloud.api.instance.server.ServerTags
import net.voxelpi.voxcloud.cloud.instance.server.AbstractCloudServerImpl
import net.voxelpi.voxcloud.controller.ControllerContextImpl
import net.voxelpi.voxcloud.controller.api.instance.InstanceDeploymentOptions
import net.voxelpi.voxcloud.controller.api.instance.server.ControllerServer
import net.voxelpi.voxcloud.controller.api.instance.server.ControllerServerConfig
import net.voxelpi.voxcloud.controller.instance.ControllerInstanceImpl
import java.nio.file.Path

class ControllerServerImpl private constructor(
    controller: ControllerContextImpl,
    override val config: ControllerServerConfig,
    eventScope: EventScope,
    entity: CloudEntitySubscription,
    directory: Path,
    deploymentOptions: InstanceDeploymentOptions,
    port: Int,
    proxyForwardingSecret: String,
) : ControllerInstanceImpl(controller, config, eventScope, entity, directory, deploymentOptions, port, proxyForwardingSecret), AbstractCloudServerImpl, ControllerServer {

    override val platform: InstancePlatform.Server = config.platform

    override fun unregister() {
        controller.instanceService.handleServerDelete(this)
    }

    companion object {

        suspend fun create(
            controller: ControllerContextImpl,
            eventScope: EventScope,
            entityService: CloudEntityService,
            config: ControllerServerConfig,
            directory: Path,
            deploymentOptions: InstanceDeploymentOptions,
            port: Int,
            proxyForwardingSecret: String,
        ): Result<ControllerServerImpl> = runCatching {
            // Create the initial property map state of the server.
            val initialProperties = config.properties.mutableCopy()
            initialProperties[InstanceProperties.LIFECYCLE_STATE] = InstanceLifecycleState.STOPPED
            initialProperties[ServerProperties.PLAYERS] = emptyList()
            initialProperties[ServerProperties.PLAYER_COUNT] = 0
            initialProperties[ServerProperties.MAX_PLAYER_COUNT] = 0
            initialProperties[ServerProperties.PORT] = port

            // Create the initial tag set state of the server.
            val initialTags = config.tags.mutableCopy()
            initialTags.add(ServerTags.SERVER)

            // Create the cloud entity of the server and subscribe to it.
            val entity = entityService.createEntity(
                CloudEntityCategories.SERVER,
                config.id,
                initialProperties,
                initialTags,
            ).getOrThrow()

            ControllerServerImpl(controller, config, eventScope, entity, directory, deploymentOptions, port, proxyForwardingSecret)
        }
    }
}
