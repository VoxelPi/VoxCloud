package net.voxelpi.voxcloud.cloud.instance

import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.instance.AsyncCloudInstanceService
import net.voxelpi.voxcloud.cloud.instance.proxy.AbstractAsyncCloudProxyImpl
import net.voxelpi.voxcloud.cloud.instance.server.AbstractAsyncCloudServerImpl
import java.util.UUID

interface AbstractAsyncCloudInstanceServiceImpl : AsyncCloudInstanceService {

    override fun instance(id: CloudId): AbstractAsyncCloudInstanceImpl?

    override fun instance(uniqueId: UUID): AbstractAsyncCloudInstanceImpl?

    override fun instance(name: String): AbstractAsyncCloudInstanceImpl?

    override fun instance(base: String, index: Int): AbstractAsyncCloudInstanceImpl?

    override fun proxy(): AbstractAsyncCloudProxyImpl?

    override fun server(id: CloudId): AbstractAsyncCloudServerImpl?

    override fun server(uniqueId: UUID): AbstractAsyncCloudServerImpl?

    override fun server(name: String): AbstractAsyncCloudServerImpl?

    override fun server(base: String, index: Int): AbstractAsyncCloudServerImpl?

    override fun servers(): Map<CloudId, AbstractAsyncCloudServerImpl>
}
