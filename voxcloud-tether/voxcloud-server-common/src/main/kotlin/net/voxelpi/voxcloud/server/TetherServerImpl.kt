package net.voxelpi.voxcloud.server

import kotlinx.coroutines.runBlocking
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.cache.CloudCache
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.cloud.api.instance.server.ServerTags
import net.voxelpi.voxcloud.cloud.api.storage.property.MonitoredPropertyMap
import net.voxelpi.voxcloud.cloud.api.storage.tag.MonitoredTagSet
import net.voxelpi.voxcloud.cloud.instance.server.CloudServerImpl
import net.voxelpi.voxcloud.server.api.TetherServer
import net.voxelpi.voxcloud.tether.TetherInstanceImpl

class TetherServerImpl(
    id: CloudId,
    cache: CloudCache,
    override val platform: InstancePlatform.Server,
) : TetherInstanceImpl(id), CloudServerImpl, TetherServer {

    override val properties: MonitoredPropertyMap = runBlocking {
        MonitoredPropertyMap.load(cache, "server:${id.uniqueId}:properties")
    }

    override val tags: MonitoredTagSet = runBlocking {
        MonitoredTagSet.load(cache, "server", id, unwatchOnDelete = false)
    }

    override suspend fun markAsOpen() {
        tags.add(ServerTags.OPEN)
    }

    override suspend fun markAsClosed() {
        tags.remove(ServerTags.OPEN)
    }

    fun cleanup() {
        properties.cleanup()
        tags.cleanup()
    }
}
