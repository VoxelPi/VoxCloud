package net.voxelpi.voxcloud.cloud.api.instance.server

import net.voxelpi.voxcloud.cloud.api.entity.AsyncCloudEntityView
import net.voxelpi.voxcloud.cloud.api.instance.CloudInstanceView
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.cloud.api.instance.server.state.CloudServerState

public interface CloudServerView : CloudInstanceView {

    override val platform: InstancePlatform.Server

    /**
     * Returns an immutable copy of the current state of the server.
     */
    public fun serverState(): CloudServerState

    /**
     * Returns an async api instance of this cloud server.
     */
    override fun async(): AsyncCloudServerView {
        return AsyncAdapter(this)
    }

    private class AsyncAdapter(
        val server: CloudServerView,
    ) : AsyncCloudServerView {

        override val entity: AsyncCloudEntityView
            get() = server.entity.async()

        override suspend fun serverState(): CloudServerState {
            return server.serverState()
        }

        override suspend fun platform(): InstancePlatform.Server {
            return server.platform
        }
    }
}
