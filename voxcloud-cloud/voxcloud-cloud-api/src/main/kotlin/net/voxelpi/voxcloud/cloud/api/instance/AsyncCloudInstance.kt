package net.voxelpi.voxcloud.cloud.api.instance

import net.voxelpi.voxcloud.cloud.api.entity.wrapper.AsyncCloudEntityWrapper

/**
 * An async view of an instance of the cloud.
 */
public interface AsyncCloudInstance : AsyncCloudEntityWrapper {

    /**
     * The platform of the instance.
     */
    public suspend fun platform(): InstancePlatform
}
