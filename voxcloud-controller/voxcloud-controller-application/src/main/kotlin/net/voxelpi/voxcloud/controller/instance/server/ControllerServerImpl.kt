package net.voxelpi.voxcloud.controller.instance.server

import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityCategories
import net.voxelpi.voxcloud.cloud.api.entity.monitor.CloudEntitySubscription
import net.voxelpi.voxcloud.cloud.api.instance.InstanceLifecycleState
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.cloud.api.instance.InstanceProperties
import net.voxelpi.voxcloud.cloud.api.instance.server.ServerProperties
import net.voxelpi.voxcloud.cloud.api.instance.server.ServerTags
import net.voxelpi.voxcloud.cloud.instance.server.CloudServerImpl
import net.voxelpi.voxcloud.controller.ControllerImpl
import net.voxelpi.voxcloud.controller.api.instance.server.ControllerServer
import net.voxelpi.voxcloud.controller.api.instance.server.ControllerServerConfig
import net.voxelpi.voxcloud.controller.instance.ControllerInstanceImpl
import java.nio.file.Path

class ControllerServerImpl private constructor(
    controller: ControllerImpl,
    override val config: ControllerServerConfig,
    entity: CloudEntitySubscription,
    directory: Path,
    port: Int,
) : ControllerInstanceImpl(controller, config, entity, directory, port), CloudServerImpl, ControllerServer {

    override val platform: InstancePlatform.Server = config.platform

    init {
        controller.cloudCache.connection.sync().set("server:${id.uniqueId}:id", id.qualifier)
    }

    override suspend fun delete() {
        super.delete()
        controller.instanceService.unregisterServer(this)
        cleanup()
    }

    companion object {

        suspend fun create(
            controller: ControllerImpl,
            config: ControllerServerConfig,
            directory: Path,
            port: Int,
        ): ControllerServerImpl {
            // Create the initial property map state of the server.
            val initialProperties = config.properties.mutableCopy()
            initialProperties[InstanceProperties.LIFECYCLE_STATE] = InstanceLifecycleState.STOPPED
            initialProperties[ServerProperties.PLAYERS] = emptyList()
            initialProperties[ServerProperties.PLAYER_COUNT] = 0
            initialProperties[ServerProperties.MAX_PLAYER_COUNT] = 0

            // Create the initial tag set state of the server.
            val initialTags = config.tags.mutableCopy()
            initialTags.add(ServerTags.SERVER)

            // Create the cloud entity of the server and subscribe to it.
            val entity = controller.entityService.createEntity(
                CloudEntityCategories.SERVER,
                config.id,
                initialProperties,
                initialTags,
            ).getOrThrow()

            return ControllerServerImpl(controller, config, entity, directory, port)
        }
    }
}
