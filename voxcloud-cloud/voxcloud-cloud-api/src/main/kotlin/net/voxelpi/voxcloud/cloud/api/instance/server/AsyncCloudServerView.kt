package net.voxelpi.voxcloud.cloud.api.instance.server

import net.voxelpi.voxcloud.cloud.api.instance.AsyncCloudInstanceView
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.cloud.api.instance.server.state.CloudServerState

public interface AsyncCloudServerView : AsyncCloudInstanceView {

    /**
     * Returns an immutable copy of the current state of the server.
     */
    public suspend fun serverState(): CloudServerState

    override suspend fun platform(): InstancePlatform.Server
}
