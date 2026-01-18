package net.voxelpi.voxcloud.cloud.api.instance.server

import net.voxelpi.voxcloud.cloud.api.entity.AsyncCloudEntity
import net.voxelpi.voxcloud.cloud.api.instance.CloudInstance
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.cloud.api.instance.server.state.CloudServerState

/**
 * A server of the cloud.
 */
public interface CloudServer : CloudServerView, CloudInstance {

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

        override suspend fun serverState(): CloudServerState {
            return server.serverState()
        }

        override suspend fun platform(): InstancePlatform.Server {
            return server.platform
        }
    }
}
