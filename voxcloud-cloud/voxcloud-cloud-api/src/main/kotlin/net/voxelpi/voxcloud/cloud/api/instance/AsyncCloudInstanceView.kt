package net.voxelpi.voxcloud.cloud.api.instance

import net.voxelpi.voxcloud.cloud.api.entity.wrapper.AsyncCloudEntityViewWrapper

public interface AsyncCloudInstanceView : AsyncCloudEntityViewWrapper {

    /**
     * The platform of the instance.
     */
    public suspend fun platform(): InstancePlatform
}
