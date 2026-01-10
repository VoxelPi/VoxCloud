package net.voxelpi.voxcloud.cloud.instance

import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityCategories
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityService
import net.voxelpi.voxcloud.cloud.instance.proxy.AbstractAsyncCloudProxyImpl
import net.voxelpi.voxcloud.cloud.instance.proxy.EntityCloudProxy
import net.voxelpi.voxcloud.cloud.instance.server.AbstractAsyncCloudServerImpl
import net.voxelpi.voxcloud.cloud.instance.server.EntityCloudServer
import java.util.UUID

class EntityCloudInstanceService(
    private val entityService: CloudEntityService,
) : AbstractAsyncCloudInstanceServiceImpl {

    override fun instance(id: CloudId): AbstractAsyncCloudInstanceImpl? {
        proxy()?.let { proxy ->
            if (proxy.id == id) {
                return proxy
            }
        }
        return server(id)
    }

    override fun instance(uniqueId: UUID): AbstractAsyncCloudInstanceImpl? {
        proxy()?.let { proxy ->
            if (proxy.uniqueId == uniqueId) {
                return proxy
            }
        }
        return server(uniqueId)
    }

    override fun instance(name: String): AbstractAsyncCloudInstanceImpl? {
        proxy()?.let { proxy ->
            if (proxy.name == name) {
                return proxy
            }
        }
        return server(name)
    }

    override fun instance(base: String, index: Int): AbstractAsyncCloudInstanceImpl? {
        val name = CloudId.create(base, index).name
        return instance(name)
    }

    override fun proxy(): AbstractAsyncCloudProxyImpl? {
        return entityService.entity(CloudEntityCategories.PROXY)?.let(::EntityCloudProxy)
    }

    override fun server(id: CloudId): AbstractAsyncCloudServerImpl? {
        return entityService.entity(CloudEntityCategories.SERVER, id)?.let(::EntityCloudServer)
    }

    override fun server(uniqueId: UUID): AbstractAsyncCloudServerImpl? {
        return entityService.entity(CloudEntityCategories.SERVER, uniqueId)?.let(::EntityCloudServer)
    }

    override fun server(name: String): AbstractAsyncCloudServerImpl? {
        return entityService.entity(CloudEntityCategories.SERVER, name)?.let(::EntityCloudServer)
    }

    override fun server(base: String, index: Int): AbstractAsyncCloudServerImpl? {
        val name = CloudId.create(base, index).name
        return entityService.entity(CloudEntityCategories.SERVER, name)?.let(::EntityCloudServer)
    }

    override fun servers(): Map<CloudId, AbstractAsyncCloudServerImpl> {
        return entityService.entities(CloudEntityCategories.SERVER).mapValues { EntityCloudServer(it.value) }
    }

    override fun serverIds(): Set<CloudId> {
        return entityService.entityIds(CloudEntityCategories.SERVER)
    }

    override fun serverCount(): Int {
        return entityService.entityCount(CloudEntityCategories.SERVER)
    }
}
