package net.voxelpi.voxcloud.cloud.api.instance.proxy

import net.voxelpi.voxcloud.cloud.api.instance.AsyncCloudInstanceView
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.cloud.api.instance.proxy.state.CloudProxyState

public interface AsyncCloudProxyView : AsyncCloudInstanceView {

    /**
     * Returns an immutable copy of the current state of the proxy.
     */
    public suspend fun proxyState(): CloudProxyState

    override suspend fun platform(): InstancePlatform.Proxy
}
