package net.voxelpi.voxcloud.server.instance.server.monitor

import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.cloud.api.instance.server.ServerProperties
import net.voxelpi.voxcloud.cloud.api.storage.property.MonitoredPropertyMap
import net.voxelpi.voxcloud.cloud.api.storage.tag.MonitoredTagSet
import net.voxelpi.voxcloud.cloud.instance.server.CloudServerImpl
import net.voxelpi.voxcloud.server.api.instance.server.WatchedServer

class WatchedServerImpl(
    override val id: CloudId,
    override val properties: MonitoredPropertyMap,
    override val tags: MonitoredTagSet,
) : WatchedServer, CloudServerImpl {

    override val platform: InstancePlatform.Server
        get() = properties[ServerProperties.PLATFORM]!!

    fun cleanup() {
        properties.cleanup()
        tags.cleanup()
    }
}
