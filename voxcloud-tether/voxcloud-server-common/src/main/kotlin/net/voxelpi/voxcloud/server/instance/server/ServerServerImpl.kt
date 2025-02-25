package net.voxelpi.voxcloud.server.instance.server

import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.cache.CloudCache
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.cloud.api.instance.server.ServerProperties
import net.voxelpi.voxcloud.cloud.api.storage.property.AsyncPropertyMap
import net.voxelpi.voxcloud.cloud.api.storage.property.RemotePropertyMap
import net.voxelpi.voxcloud.cloud.api.storage.tag.AsyncTagSet
import net.voxelpi.voxcloud.cloud.api.storage.tag.RemoteTagSet
import net.voxelpi.voxcloud.cloud.instance.server.AsyncCloudServerImpl
import net.voxelpi.voxcloud.server.TetherServerImpl
import net.voxelpi.voxcloud.server.api.instance.server.ServerServer
import net.voxelpi.voxcloud.server.instance.ServerInstanceImpl

sealed class ServerServerImpl : AsyncCloudServerImpl, ServerInstanceImpl, ServerServer {

    override suspend fun platform(): InstancePlatform.Server {
        return properties[ServerProperties.PLATFORM]!!
    }

    /**
     * Represents the local server itself.
     * Wraps the local [TetherServerImpl].
     */
    class Tether(
        private val server: TetherServerImpl,
    ) : ServerServerImpl() {

        override val id: CloudId
            get() = server.id

        override val properties: AsyncPropertyMap
            get() = server.properties.async()

        override val tags: AsyncTagSet
            get() = server.tags.async()
    }

    /**
     * Represents a server in the cloud that isn't this server.
     */
    class Remote(
        override val id: CloudId,
        cloudCache: CloudCache,
    ) : ServerServerImpl() {

        override val properties: RemotePropertyMap = RemotePropertyMap(cloudCache, "server:${id.uniqueId}:properties")

        override val tags: RemoteTagSet = RemoteTagSet(cloudCache, "server:${id.uniqueId}:tags")
    }
}
