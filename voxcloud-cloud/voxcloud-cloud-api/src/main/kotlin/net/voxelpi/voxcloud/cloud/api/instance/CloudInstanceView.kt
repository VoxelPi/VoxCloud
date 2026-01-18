package net.voxelpi.voxcloud.cloud.api.instance

import net.voxelpi.voxcloud.cloud.api.entity.AsyncCloudEntityView
import net.voxelpi.voxcloud.cloud.api.entity.wrapper.CloudEntityViewWrapper

public interface CloudInstanceView : CloudEntityViewWrapper {

    /**
     * The platform of the instance.
     */
    public val platform: InstancePlatform

    /**
     * Returns an async api instance of this cloud instance.
     */
    override fun async(): AsyncCloudInstanceView {
        return AsyncAdapter(this)
    }

    private class AsyncAdapter(
        val instance: CloudInstanceView,
    ) : AsyncCloudInstanceView {

        override val entity: AsyncCloudEntityView
            get() = instance.entity.async()

        override suspend fun platform(): InstancePlatform {
            return instance.platform
        }
    }
}
