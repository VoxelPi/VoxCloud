package net.voxelpi.voxcloud.cloud.api.instance.proxy

import net.voxelpi.voxcloud.cloud.api.entity.AsyncCloudEntity
import net.voxelpi.voxcloud.cloud.api.instance.CloudInstance
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.cloud.api.instance.proxy.state.CloudProxyState

/**
 * A proxy of the cloud.
 */
public interface CloudProxy : CloudProxyView, CloudInstance {

    /**
     * Returns an async api instance of this cloud proxy.
     */
    override fun async(): AsyncCloudProxy {
        return AsyncAdapter(this)
    }

    private class AsyncAdapter(
        val instance: CloudProxy,
    ) : AsyncCloudProxy {

        override val entity: AsyncCloudEntity
            get() = instance.entity.async()

        override suspend fun proxyState(): CloudProxyState {
            return instance.proxyState()
        }

        override suspend fun platform(): InstancePlatform.Proxy {
            return instance.platform
        }
    }
}
