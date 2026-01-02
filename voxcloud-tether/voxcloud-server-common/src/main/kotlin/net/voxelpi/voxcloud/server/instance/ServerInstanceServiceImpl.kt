package net.voxelpi.voxcloud.server.instance

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityCategories
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityService
import net.voxelpi.voxcloud.cloud.api.instance.server.ServerTags
import net.voxelpi.voxcloud.cloud.api.util.KeyFilter
import net.voxelpi.voxcloud.cloud.api.util.containsAll
import net.voxelpi.voxcloud.cloud.instance.AsyncCloudInstanceServiceImpl
import net.voxelpi.voxcloud.server.TetherServerImpl
import net.voxelpi.voxcloud.server.api.instance.ServerInstanceService
import net.voxelpi.voxcloud.server.api.instance.server.WatchedServerMonitor
import net.voxelpi.voxcloud.server.instance.proxy.ServerProxyImpl
import net.voxelpi.voxcloud.server.instance.server.ServerServerImpl
import net.voxelpi.voxcloud.server.instance.server.monitor.WatchedServerMonitorImpl
import java.util.UUID

class ServerInstanceServiceImpl(
    private val entityService: CloudEntityService,
    private val tetherServer: TetherServerImpl,
) : AsyncCloudInstanceServiceImpl, ServerInstanceService {

    override val serverIds: Set<CloudId>
        get() = entityService.entityIds(CloudEntityCategories.SERVER)

    override val proxyId: CloudId?
        get() = entityService.entityId(CloudEntityCategories.PROXY)

    override suspend fun instance(id: CloudId): ServerInstanceImpl? {
        // Check if the id is of the proxy.
        if (id == proxyId) {
            return ServerProxyImpl.load(id, entityService)
        }

        // Check if a server exists with that cloud id.
        return server(id)
    }

    override suspend fun instance(uniqueId: UUID): ServerInstanceImpl? {
        // Check if the unique id is of the proxy.
        if (uniqueId == proxyId?.uniqueId && proxyId != null) {
            return ServerProxyImpl.load(proxyId!!, entityService)
        }

        // Check if a server exists with that unique id.
        return server(uniqueId)
    }

    override suspend fun instance(name: String): ServerInstanceImpl? {
        // Check if the name is of the proxy.
        if (name == proxyId?.name && proxyId != null) {
            return ServerProxyImpl.load(proxyId!!, entityService)
        }

        // Check if a server exists with that name.
        return server(name)
    }

    override suspend fun instance(base: String, index: Int): ServerInstanceImpl? {
        return instance(CloudId.create(base, index).name)
    }

    override fun instances(): Flow<ServerInstanceImpl> {
        return flow {
            proxyId?.let { emit(ServerProxyImpl.load(proxyId!!, entityService)!!) }
            for (serverId in serverIds) {
                // Emit the tether server for this tether.
                if (serverId == tetherServer.id) {
                    emit(ServerServerImpl.Tether(tetherServer))
                    continue
                }

                // Try getting a subscription.
                entityService.weakEntitySubscription(CloudEntityCategories.SERVER, serverId)?.let { entity ->
                    emit(ServerServerImpl.Watched(entity))
                    continue
                }

                // Emit remote server.
                ServerServerImpl.Remote.fetch(serverId, entityService)?.let { emit(it) }
            }
        }
    }

    override fun instanceIds(): Collection<CloudId> {
        val instanceIds = mutableSetOf<CloudId>()
        instanceIds.addAll(serverIds)
        proxyId?.let(instanceIds::add)
        return instanceIds
    }

    override fun instanceCount(): Int {
        return serverIds.size + 1
    }

    override suspend fun proxy(): ServerProxyImpl? {
        return proxyId?.let { ServerProxyImpl.load(proxyId!!, entityService) }
    }

    override suspend fun server(id: CloudId): ServerServerImpl? {
        // Check if the id is of the tether server.
        if (id == tetherServer.id) {
            return ServerServerImpl.Tether(tetherServer)
        }

        // Try getting a subscription.
        entityService.weakEntitySubscription(CloudEntityCategories.SERVER, id)?.let { entity ->
            return ServerServerImpl.Watched(entity)
        }

        // Check if the id is of any remote server.
        if (id in serverIds) {
            return ServerServerImpl.Remote.fetch(id, entityService)
        }

        // No instance found.
        return null
    }

    override suspend fun server(uniqueId: UUID): ServerServerImpl? {
        // Check if the id is of the tether server.
        if (uniqueId == tetherServer.id.uniqueId) {
            return ServerServerImpl.Tether(tetherServer)
        }

        // Get the id of the server.
        val id = serverIds.find { it.uniqueId == uniqueId } ?: return null

        // Try getting a subscription.
        entityService.weakEntitySubscription(CloudEntityCategories.SERVER, id)?.let { entity ->
            return ServerServerImpl.Watched(entity)
        }

        // Return a remote server.
        return ServerServerImpl.Remote.fetch(id, entityService)
    }

    override suspend fun server(name: String): ServerServerImpl? {
        // Check if the id is of the tether server.
        if (name == tetherServer.id.name) {
            return ServerServerImpl.Tether(tetherServer)
        }

        // Get the id of the server.
        val id = serverIds.find { it.name == name } ?: return null

        // Try getting a subscription.
        entityService.weakEntitySubscription(CloudEntityCategories.SERVER, id)?.let { entity ->
            return ServerServerImpl.Watched(entity)
        }

        // Return a remote server.
        return ServerServerImpl.Remote.fetch(id, entityService)
    }

    override suspend fun server(base: String, index: Int): ServerServerImpl? {
        return server("$base-$index")
    }

    override fun servers(): Flow<ServerServerImpl> {
        return flow {
            for (serverId in serverIds) {
                // Emit the tether server for this tether.
                if (serverId == tetherServer.id) {
                    emit(ServerServerImpl.Tether(tetherServer))
                    continue
                }

                // Try getting a subscription.
                entityService.weakEntitySubscription(CloudEntityCategories.SERVER, serverId)?.let { entity ->
                    emit(ServerServerImpl.Watched(entity))
                    continue
                }

                // Emit remote server.
                ServerServerImpl.Remote.fetch(serverId, entityService)?.let { emit(it) }
            }
        }
    }

    override fun serverIds(): Collection<CloudId> {
        return serverIds
    }

    override fun serverCount(): Int {
        return serverIds.size
    }

    override suspend fun createServerMonitor(tagFilter: KeyFilter, openOnly: Boolean, descriptor: String): Result<WatchedServerMonitor> = runCatching {
        val actualFilter = if (openOnly) {
            tagFilter and containsAll(ServerTags.OPEN)
        } else {
            tagFilter
        }

        val monitor = entityService.createEntityMonitor(CloudEntityCategories.SERVER, actualFilter, descriptor).getOrThrow()
        WatchedServerMonitorImpl(monitor)
    }
}
