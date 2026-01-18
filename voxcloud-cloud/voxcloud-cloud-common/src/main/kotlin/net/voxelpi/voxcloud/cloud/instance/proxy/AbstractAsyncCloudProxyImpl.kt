package net.voxelpi.voxcloud.cloud.instance.proxy

import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.cloud.api.instance.proxy.AsyncCloudProxy
import net.voxelpi.voxcloud.cloud.api.instance.proxy.ProxyProperties
import net.voxelpi.voxcloud.cloud.api.instance.proxy.state.CloudProxyState
import net.voxelpi.voxcloud.cloud.api.instance.proxy.state.MutableCloudProxyState
import net.voxelpi.voxcloud.cloud.instance.AbstractAsyncCloudInstanceImpl

interface AbstractAsyncCloudProxyImpl : AbstractAsyncCloudInstanceImpl, AsyncCloudProxy {

    override suspend fun proxyState(): CloudProxyState {
        return MutableCloudProxyState(entityState().mutableCopy())
    }

    override suspend fun platform(): InstancePlatform.Proxy {
        return properties[ProxyProperties.PLATFORM]
            ?: throw IllegalStateException("Missing platform property for proxy $id (${id.uniqueId})")
    }
}
