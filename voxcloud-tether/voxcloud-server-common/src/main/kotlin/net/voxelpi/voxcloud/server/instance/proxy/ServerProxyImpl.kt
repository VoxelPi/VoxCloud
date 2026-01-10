package net.voxelpi.voxcloud.server.instance.proxy

import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.entity.AsyncCloudEntity
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityCategories
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityService
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.cloud.api.instance.proxy.ProxyProperties
import net.voxelpi.voxcloud.cloud.instance.proxy.AbstractAsyncCloudProxyImpl
import net.voxelpi.voxcloud.server.api.instance.proxy.ServerProxy
import net.voxelpi.voxcloud.server.instance.ServerInstanceImpl

class ServerProxyImpl private constructor(
    override val id: CloudId,
    override val entity: AsyncCloudEntity,
) : AbstractAsyncCloudProxyImpl, ServerInstanceImpl, ServerProxy {

    override suspend fun platform(): InstancePlatform.Proxy {
        return properties[ProxyProperties.PLATFORM]!!
    }

    companion object {
        fun load(id: CloudId, entityService: CloudEntityService): ServerProxyImpl? {
            val entity = entityService.entity(CloudEntityCategories.PROXY) ?: return null
            return ServerProxyImpl(id, entity)
        }
    }
}
