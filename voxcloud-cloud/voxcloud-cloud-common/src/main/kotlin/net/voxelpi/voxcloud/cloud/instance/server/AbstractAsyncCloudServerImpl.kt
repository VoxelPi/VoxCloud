package net.voxelpi.voxcloud.cloud.instance.server

import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.cloud.api.instance.server.AsyncCloudServer
import net.voxelpi.voxcloud.cloud.api.instance.server.ServerProperties
import net.voxelpi.voxcloud.cloud.api.instance.server.state.CloudServerState
import net.voxelpi.voxcloud.cloud.api.instance.server.state.MutableCloudServerState
import net.voxelpi.voxcloud.cloud.instance.AbstractAsyncCloudInstanceImpl

interface AbstractAsyncCloudServerImpl : AbstractAsyncCloudInstanceImpl, AsyncCloudServer {

    override suspend fun serverState(): CloudServerState {
        return MutableCloudServerState(entityState().mutableCopy())
    }

    override suspend fun platform(): InstancePlatform.Server {
        return properties[ServerProperties.PLATFORM]
            ?: throw IllegalStateException("Missing platform property for server $id (${id.uniqueId})")
    }
}
