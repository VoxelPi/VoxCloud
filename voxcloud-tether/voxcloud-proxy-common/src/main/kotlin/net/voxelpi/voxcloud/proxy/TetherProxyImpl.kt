package net.voxelpi.voxcloud.proxy

import kotlinx.coroutines.runBlocking
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.cache.CloudCache
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.cloud.api.storage.property.MonitoredPropertyMap
import net.voxelpi.voxcloud.cloud.api.storage.tag.MonitoredTagSet
import net.voxelpi.voxcloud.proxy.api.TetherProxy
import net.voxelpi.voxcloud.proxy.cloud.instance.ProxyInstanceImpl
import net.voxelpi.voxcloud.proxy.cloud.instance.proxy.ProxyProxyImpl
import net.voxelpi.voxcloud.tether.TetherInstanceImpl

class TetherProxyImpl(
    id: CloudId,
    cache: CloudCache,
    override val platform: InstancePlatform.Proxy,
) : TetherInstanceImpl(id), ProxyInstanceImpl, TetherProxy, ProxyProxyImpl {

    override val properties: MonitoredPropertyMap = runBlocking {
        MonitoredPropertyMap.load(cache, "proxy:${id.uniqueId}:properties")
    }

    override val tags: MonitoredTagSet = runBlocking {
        MonitoredTagSet.load(cache, "proxy:${id.uniqueId}:tags", false)
    }

    init {
        runBlocking {}
    }

    fun cleanup() {
        properties.cleanup()
        tags.cleanup()
    }
}
