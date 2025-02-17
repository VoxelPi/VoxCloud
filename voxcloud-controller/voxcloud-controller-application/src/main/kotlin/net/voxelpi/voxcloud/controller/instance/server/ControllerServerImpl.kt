package net.voxelpi.voxcloud.controller.instance.server

import kotlinx.coroutines.runBlocking
import net.kyori.adventure.key.Key
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.cloud.api.instance.InstanceProperties
import net.voxelpi.voxcloud.cloud.api.storage.property.MutableSyncedPropertyMap
import net.voxelpi.voxcloud.cloud.api.storage.tag.MonitoredTagSet
import net.voxelpi.voxcloud.controller.CloudControllerImpl
import net.voxelpi.voxcloud.controller.api.instance.server.ControllerServer
import net.voxelpi.voxcloud.controller.api.instance.server.ControllerServerConfig
import net.voxelpi.voxcloud.controller.instance.ControllerInstanceImpl
import java.nio.file.Path

class ControllerServerImpl(
    controller: CloudControllerImpl,
    override val config: ControllerServerConfig,
    directory: Path,
    port: Int,
) : ControllerInstanceImpl(controller, config, directory, port), ControllerServer {

    override val platform: InstancePlatform.Server = config.platform

    override val properties: MutableSyncedPropertyMap = runBlocking {
        MutableSyncedPropertyMap.create(controller.cloudCache, "server:${id.uniqueId}:properties") {
            this[InstanceProperties.LIFECYCLE_STATE] = lifecycleState
            this[InstanceProperties.PLAYERS] = emptyList()
        }
    }

    override val tags: MonitoredTagSet = runBlocking {
        MonitoredTagSet.create(controller.cloudCache, "server:${id.uniqueId}:tags", setOf(Key.key("voxcloud", "test")))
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
}
