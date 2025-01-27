package net.voxelpi.voxcloud.server

import kotlinx.coroutines.runBlocking
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.cache.CloudCache
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.cloud.api.instance.server.ServerProperties
import net.voxelpi.voxcloud.cloud.api.storage.property.MutablePropertyMap
import net.voxelpi.voxcloud.cloud.api.storage.property.MutableSyncedPropertyMap
import net.voxelpi.voxcloud.cloud.api.storage.tag.MutableTagSet
import net.voxelpi.voxcloud.server.api.TetherServer
import net.voxelpi.voxcloud.tether.TetherInstanceImpl

class TetherServerImpl(
    id: CloudId,
    cache: CloudCache,
    override val platform: InstancePlatform.Server,
) : TetherInstanceImpl(id), TetherServer {

    override val port: Int
        get() = TODO("Not yet implemented")

    override val properties: MutablePropertyMap = runBlocking {
        MutableSyncedPropertyMap.load(cache, "server:${id.uniqueId}:properties")
    }

    override val tags: MutableTagSet
        get() = TODO("Not yet implemented")

    init {
        runBlocking {
            properties[ServerProperties.OPEN] = true
        }
    }
}
