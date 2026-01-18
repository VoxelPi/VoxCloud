package net.voxelpi.voxcloud.cloud.instance.proxy

import net.voxelpi.voxcloud.cloud.api.instance.proxy.CloudProxy
import net.voxelpi.voxcloud.cloud.api.instance.proxy.state.CloudProxyState
import net.voxelpi.voxcloud.cloud.api.instance.proxy.state.MutableCloudProxyState
import net.voxelpi.voxcloud.cloud.instance.AbstractCloudInstanceImpl

interface AbstractCloudProxyImpl : AbstractCloudInstanceImpl, CloudProxy {

    override fun proxyState(): CloudProxyState {
        return MutableCloudProxyState(entityState().mutableCopy())
    }
}
