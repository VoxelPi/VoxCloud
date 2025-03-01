package net.voxelpi.voxcloud.controller.instance.server

import kotlinx.coroutines.runBlocking
import net.kyori.adventure.key.Key
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.cloud.api.instance.InstanceProperties
import net.voxelpi.voxcloud.cloud.api.instance.server.ServerProperties
import net.voxelpi.voxcloud.cloud.api.storage.property.MonitoredPropertyMap
import net.voxelpi.voxcloud.cloud.api.storage.tag.MonitoredTagSet
import net.voxelpi.voxcloud.cloud.instance.server.CloudServerImpl
import net.voxelpi.voxcloud.controller.ControllerImpl
import net.voxelpi.voxcloud.controller.api.instance.server.ControllerServer
import net.voxelpi.voxcloud.controller.api.instance.server.ControllerServerConfig
import net.voxelpi.voxcloud.controller.instance.ControllerInstanceImpl
import java.nio.file.Path

class ControllerServerImpl(
    controller: ControllerImpl,
    override val config: ControllerServerConfig,
    directory: Path,
    port: Int,
) : ControllerInstanceImpl(controller, config, directory, port), CloudServerImpl, ControllerServer {

    override val platform: InstancePlatform.Server = config.platform

    override val properties: MonitoredPropertyMap = runBlocking {
        val initialProperties = config.properties.mutableCopy()
        initialProperties[InstanceProperties.LIFECYCLE_STATE] = lifecycleState
        initialProperties[ServerProperties.PLAYERS] = emptyList()
        initialProperties[ServerProperties.PLAYER_COUNT] = 0
        initialProperties[ServerProperties.MAX_PLAYER_COUNT] = 0
        MonitoredPropertyMap.create(controller.cloudCache, "server:${id.uniqueId}:properties", initialProperties, false)
    }

    override val tags: MonitoredTagSet = runBlocking {
        val initialTags = config.tags.mutableCopy()
        initialTags.add(Key.key("voxcloud", "server"))
        MonitoredTagSet.create(initialTags, controller.cloudCache, "server", id)
    }

    init {
        controller.cloudCache.connection.sync().set("server:${id.uniqueId}:id", id.qualifier)
    }

    override fun cleanup() {
        super.cleanup()
        controller.cloudCache.connection.sync().del(
            "server:${id.uniqueId}:properties",
            "server:${id.uniqueId}:tags",
            "server:${id.uniqueId}:id",
        )
    }

    override fun delete() {
        super.delete()
        controller.instanceService.unregisterServer(this)
        cleanup()
    }
}
