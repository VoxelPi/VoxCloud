package net.voxelpi.voxcloud.cloud.api.instance.proxy

import net.voxelpi.voxcloud.cloud.api.entity.AsyncCloudEntity
import net.voxelpi.voxcloud.cloud.api.instance.CloudInstance
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform

/**
 * A proxy of the cloud.
 */
public interface CloudProxy : CloudInstance {

    override val platform: InstancePlatform.Proxy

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

        override suspend fun platform(): InstancePlatform.Proxy {
            return instance.platform
        }
    }
}
