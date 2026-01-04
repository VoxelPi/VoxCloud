package net.voxelpi.voxcloud.cloud.api.instance.server

import net.voxelpi.voxcloud.cloud.api.entity.AsyncCloudEntity
import net.voxelpi.voxcloud.cloud.api.instance.CloudInstance
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform

/**
 * A server of the cloud.
 */
public interface CloudServer : CloudInstance {

    override val platform: InstancePlatform.Server

    /**
     * Returns an async api instance of this cloud server.
     */
    override fun async(): AsyncCloudServer {
        return AsyncAdapter(this)
    }

    private class AsyncAdapter(
        val server: CloudServer,
    ) : AsyncCloudServer {

        override val entity: AsyncCloudEntity
            get() = server.entity.async()

        override suspend fun platform(): InstancePlatform.Server {
            return server.platform
        }
    }
}
