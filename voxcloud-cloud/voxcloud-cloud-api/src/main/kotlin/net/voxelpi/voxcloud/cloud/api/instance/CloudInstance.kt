package net.voxelpi.voxcloud.cloud.api.instance

import net.voxelpi.voxcloud.cloud.api.entity.AsyncCloudEntity
import net.voxelpi.voxcloud.cloud.api.entity.wrapper.CloudEntityWrapper

/**
 * An instance of the cloud.
 */
public interface CloudInstance : CloudInstanceView, CloudEntityWrapper {

    /**
     * Returns an async api instance of this cloud instance.
     */
    override fun async(): AsyncCloudInstance {
        return AsyncAdapter(this)
    }

    private class AsyncAdapter(
        val instance: CloudInstance,
    ) : AsyncCloudInstance {

        override val entity: AsyncCloudEntity
            get() = instance.entity.async()

        override suspend fun platform(): InstancePlatform {
            return instance.platform
        }
    }
}
