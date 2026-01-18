package net.voxelpi.voxcloud.cloud.instance.server

import net.voxelpi.voxcloud.cloud.api.instance.server.CloudServer
import net.voxelpi.voxcloud.cloud.api.instance.server.state.CloudServerState
import net.voxelpi.voxcloud.cloud.api.instance.server.state.MutableCloudServerState
import net.voxelpi.voxcloud.cloud.instance.AbstractCloudInstanceImpl

interface AbstractCloudServerImpl : AbstractCloudInstanceImpl, CloudServer {

    override fun serverState(): CloudServerState {
        return MutableCloudServerState(entityState().mutableCopy())
    }
}
