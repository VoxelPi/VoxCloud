package net.voxelpi.voxcloud.cloud.instance

import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.instance.AsyncCloudInstanceService
import net.voxelpi.voxcloud.cloud.instance.proxy.AbstractAsyncCloudProxyImpl
import net.voxelpi.voxcloud.cloud.instance.server.AbstractAsyncCloudServerImpl
import java.util.UUID

interface AbstractAsyncCloudInstanceServiceImpl : AsyncCloudInstanceService {

    override suspend fun instance(id: CloudId): AbstractAsyncCloudInstanceImpl?

    override suspend fun instance(uniqueId: UUID): AbstractAsyncCloudInstanceImpl?

    override suspend fun instance(name: String): AbstractAsyncCloudInstanceImpl?

    override suspend fun instance(base: String, index: Int): AbstractAsyncCloudInstanceImpl?

    override suspend fun proxy(): AbstractAsyncCloudProxyImpl?

    override suspend fun server(id: CloudId): AbstractAsyncCloudServerImpl?

    override suspend fun server(uniqueId: UUID): AbstractAsyncCloudServerImpl?

    override suspend fun server(name: String): AbstractAsyncCloudServerImpl?

    override suspend fun server(base: String, index: Int): AbstractAsyncCloudServerImpl?

    override fun servers(): Map<CloudId, AbstractAsyncCloudServerImpl>
}
