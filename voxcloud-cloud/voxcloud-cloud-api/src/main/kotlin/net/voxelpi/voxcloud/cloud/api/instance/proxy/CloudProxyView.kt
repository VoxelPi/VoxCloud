package net.voxelpi.voxcloud.cloud.api.instance.proxy

import net.voxelpi.voxcloud.cloud.api.entity.AsyncCloudEntityView
import net.voxelpi.voxcloud.cloud.api.instance.CloudInstanceView
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.cloud.api.instance.proxy.state.CloudProxyState

public interface CloudProxyView : CloudInstanceView {

    override val platform: InstancePlatform.Proxy

    /**
     * Returns an immutable copy of the current state of the proxy.
     */
    public fun proxyState(): CloudProxyState

    /**
     * Returns an async api instance of this cloud proxy.
     */
    override fun async(): AsyncCloudProxyView {
        return AsyncAdapter(this)
    }

    private class AsyncAdapter(
        val instance: CloudProxyView,
    ) : AsyncCloudProxyView {

        override val entity: AsyncCloudEntityView
            get() = instance.entity.async()

        override suspend fun proxyState(): CloudProxyState {
            return instance.proxyState()
        }

        override suspend fun platform(): InstancePlatform.Proxy {
            return instance.platform
        }
    }
}
