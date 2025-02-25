package net.voxelpi.voxcloud.cloud.api.instance.server

import net.voxelpi.voxcloud.cloud.api.instance.AsyncCloudInstance
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform

public interface AsyncCloudServer : AsyncCloudInstance {

    override suspend fun platform(): InstancePlatform.Server
}
