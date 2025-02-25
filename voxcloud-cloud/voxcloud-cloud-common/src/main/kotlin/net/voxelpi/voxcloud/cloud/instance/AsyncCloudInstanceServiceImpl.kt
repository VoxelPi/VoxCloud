package net.voxelpi.voxcloud.cloud.instance

import kotlinx.coroutines.flow.Flow
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.instance.AsyncCloudInstanceService
import net.voxelpi.voxcloud.cloud.instance.proxy.AsyncCloudProxyImpl
import net.voxelpi.voxcloud.cloud.instance.server.AsyncCloudServerImpl
import java.util.UUID

interface AsyncCloudInstanceServiceImpl : AsyncCloudInstanceService {

    override suspend fun instance(id: CloudId): AsyncCloudInstanceImpl?

    override suspend fun instance(uniqueId: UUID): AsyncCloudInstanceImpl?

    override suspend fun instance(name: String): AsyncCloudInstanceImpl?

    override suspend fun instance(base: String, index: Int): AsyncCloudInstanceImpl?

    override fun instances(): Flow<AsyncCloudInstanceImpl>

    override suspend fun proxy(): AsyncCloudProxyImpl?

    override suspend fun server(id: CloudId): AsyncCloudServerImpl?

    override suspend fun server(uniqueId: UUID): AsyncCloudServerImpl?

    override suspend fun server(name: String): AsyncCloudServerImpl?

    override suspend fun server(base: String, index: Int): AsyncCloudServerImpl?

    override fun servers(): Flow<AsyncCloudServerImpl>
}
