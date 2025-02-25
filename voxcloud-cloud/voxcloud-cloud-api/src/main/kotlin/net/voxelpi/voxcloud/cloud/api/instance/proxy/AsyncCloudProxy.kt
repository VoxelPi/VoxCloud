package net.voxelpi.voxcloud.cloud.api.instance.proxy

import net.voxelpi.voxcloud.cloud.api.instance.AsyncCloudInstance
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform

public interface AsyncCloudProxy : AsyncCloudInstance {

    override suspend fun platform(): InstancePlatform.Proxy
}
