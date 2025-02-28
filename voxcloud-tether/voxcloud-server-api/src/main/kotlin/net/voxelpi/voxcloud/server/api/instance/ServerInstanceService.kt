package net.voxelpi.voxcloud.server.api.instance

import kotlinx.coroutines.flow.Flow
import net.kyori.adventure.key.Key
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.instance.AsyncCloudInstanceService
import net.voxelpi.voxcloud.server.api.instance.proxy.ServerProxy
import net.voxelpi.voxcloud.server.api.instance.server.ServerServer
import net.voxelpi.voxcloud.server.api.instance.server.WatchedServerMonitor
import java.util.UUID

public interface ServerInstanceService : AsyncCloudInstanceService {

    override suspend fun instance(id: CloudId): ServerInstance?

    override suspend fun instance(uniqueId: UUID): ServerInstance?

    override suspend fun instance(name: String): ServerInstance?

    override suspend fun instance(base: String, index: Int): ServerInstance?

    override fun instances(): Flow<ServerInstance>

    override suspend fun proxy(): ServerProxy?

    override suspend fun server(id: CloudId): ServerServer?

    override suspend fun server(uniqueId: UUID): ServerServer?

    override suspend fun server(name: String): ServerServer?

    override suspend fun server(base: String, index: Int): ServerServer?

    override fun servers(): Flow<ServerServer>

    public suspend fun createServerMonitor(watchedTags: Collection<Key>, openOnly: Boolean = false): WatchedServerMonitor
}
