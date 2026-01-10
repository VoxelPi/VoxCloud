package net.voxelpi.voxcloud.server.instance.server

import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.entity.AsyncCloudEntity
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityCategories
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityService
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntitySubscription
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.cloud.api.instance.server.ServerProperties
import net.voxelpi.voxcloud.cloud.instance.server.AbstractAsyncCloudServerImpl
import net.voxelpi.voxcloud.server.AbstractServerContextImpl
import net.voxelpi.voxcloud.server.api.instance.server.ServerServer
import net.voxelpi.voxcloud.server.instance.ServerInstanceImpl

sealed class ServerServerImpl : AbstractAsyncCloudServerImpl, ServerInstanceImpl, ServerServer {

    /**
     * Represents the local server itself.
     * Wraps the local [TetherServerImpl].
     */
    class Tether(
        val server: AbstractServerContextImpl,
    ) : ServerServerImpl() {

        override val entity: AsyncCloudEntity
            get() = server.entity.async()

        override suspend fun platform(): InstancePlatform.Server {
            return server.platform
        }
    }

    /**
     * Represents a server in the cloud that isn't this server.
     */
    class Remote(
        override val id: CloudId,
        override val entity: AsyncCloudEntity,
    ) : ServerServerImpl() {

        override suspend fun platform(): InstancePlatform.Server {
            return properties[ServerProperties.PLATFORM]!!
        }

        companion object {
            fun fetch(id: CloudId, entityService: CloudEntityService): Remote? {
                val entity = entityService.entity(CloudEntityCategories.SERVER, id) ?: return null
                return Remote(id, entity)
            }
        }
    }

    /**
     * Represents a server in the cloud that is being actively watched by this server instance.
     */
    class Watched(
        val entitySubscription: CloudEntitySubscription,
    ) : ServerServerImpl() {

        override val entity: AsyncCloudEntity = entitySubscription.async()

        override suspend fun platform(): InstancePlatform.Server {
            return properties[ServerProperties.PLATFORM]!!
        }
    }
}
