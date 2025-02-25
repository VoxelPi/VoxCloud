package net.voxelpi.voxcloud.server.instance.proxy

import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.cache.CloudCache
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.cloud.api.instance.proxy.ProxyProperties
import net.voxelpi.voxcloud.cloud.api.storage.property.RemotePropertyMap
import net.voxelpi.voxcloud.cloud.api.storage.tag.RemoteTagSet
import net.voxelpi.voxcloud.cloud.instance.proxy.AsyncCloudProxyImpl
import net.voxelpi.voxcloud.server.api.instance.proxy.ServerProxy
import net.voxelpi.voxcloud.server.instance.ServerInstanceImpl

class ServerProxyImpl(
    override val id: CloudId,
    private val cloudCache: CloudCache,
) : AsyncCloudProxyImpl, ServerInstanceImpl, ServerProxy {

    override val properties: RemotePropertyMap = RemotePropertyMap(cloudCache, "server:${id.uniqueId}:properties")

    override val tags: RemoteTagSet = RemoteTagSet(cloudCache, "server:${id.uniqueId}:tags")

    override suspend fun platform(): InstancePlatform.Proxy {
        return properties[ProxyProperties.PLATFORM]!!
    }
}
