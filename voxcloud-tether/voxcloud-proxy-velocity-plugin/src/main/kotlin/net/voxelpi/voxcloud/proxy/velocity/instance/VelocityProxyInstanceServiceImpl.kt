package net.voxelpi.voxcloud.proxy.velocity.instance

import com.velocitypowered.api.proxy.server.RegisteredServer
import com.velocitypowered.api.proxy.server.ServerInfo
import net.kyori.adventure.key.Key
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityCategories
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityService
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntitySubscription
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityTracker
import net.voxelpi.voxcloud.cloud.api.instance.InstanceTags
import net.voxelpi.voxcloud.cloud.api.instance.server.ServerProperties
import net.voxelpi.voxcloud.cloud.api.util.containsAll
import net.voxelpi.voxcloud.proxy.instance.AbstractProxyInstanceServiceImpl
import net.voxelpi.voxcloud.proxy.velocity.VelocityProxyContextImpl
import net.voxelpi.voxcloud.proxy.velocity.api.instance.VelocityProxyInstanceService
import net.voxelpi.voxcloud.proxy.velocity.instance.server.VelocityProxyServerImpl
import org.slf4j.Logger
import java.net.InetSocketAddress
import java.util.UUID
import kotlin.jvm.optionals.getOrElse

class VelocityProxyInstanceServiceImpl(
    tacker: CloudEntityTracker,
    private val proxy: VelocityProxyContextImpl,
    private val logger: Logger,
) : AbstractProxyInstanceServiceImpl(tacker), VelocityProxyInstanceService {

    override fun registerServer(entity: CloudEntitySubscription) {
        if (proxy.minecraftProxy.getServer(entity.id.name).isPresent) {
            logger.error("Trying to register an already existing server '${entity.id}' (${entity.uniqueId})")
            throw IllegalStateException("Trying to register an already existing server '${entity.id}' (${entity.uniqueId})")
        }

        // Get the port of the server.
        val port: Int = entity.properties[ServerProperties.PORT] ?: run {
            logger.info("Cannot register server '${entity.id}' (${entity.uniqueId}) because it is missing the ${ServerProperties.PORT.key} property")
            return
        }

        // Register the server in the velocity server registry.
        val velocityServerInfo = ServerInfo(entity.name, InetSocketAddress("localhost", port))
        val velocityServer = proxy.minecraftProxy.registerServer(velocityServerInfo)

        val server = VelocityProxyServerImpl(proxy, entity, velocityServer)
        logger.info("Registered server '${server.name}' (${server.uniqueId}): $velocityServerInfo")
    }

    override fun unregisterServer(entity: CloudEntitySubscription) {
        val server = server(entity)

        // Unregister the server from the velocity server registry.
        proxy.minecraftProxy.unregisterServer(server.velocityServer.serverInfo)
        logger.info("Unregistered server '${server.id.name}' (${server.id.uniqueId})")
    }

    override fun instance(id: CloudId): VelocityProxyInstanceImpl? {
        if (id == proxy.id) {
            return proxy
        }
        return server(id)
    }

    override fun instance(uniqueId: UUID): VelocityProxyInstanceImpl? {
        if (uniqueId == proxy.uniqueId) {
            return proxy
        }
        return server(uniqueId)
    }

    override fun instance(name: String): VelocityProxyInstanceImpl? {
        if (name == proxy.name) {
            return proxy
        }
        return server(name)
    }

    override fun instance(base: String, index: Int): VelocityProxyInstanceImpl? {
        val name = CloudId.create(base, index).name
        return instance(name)
    }

    override fun proxy(): VelocityProxyContextImpl {
        return proxy
    }

    override fun server(entity: CloudEntitySubscription): VelocityProxyServerImpl {
        val velocityServer = proxy.minecraftProxy.getServer(entity.id.name).getOrElse {
            throw IllegalStateException("Server ${entity.id.name} not found")
        }
        return VelocityProxyServerImpl(proxy, entity, velocityServer)
    }

    override fun server(id: CloudId): VelocityProxyServerImpl? {
        return tracker.entities[id]?.let(::server)
    }

    override fun server(uniqueId: UUID): VelocityProxyServerImpl? {
        return tracker.entityId(uniqueId)?.let(::server)
    }

    override fun server(name: String): VelocityProxyServerImpl? {
        return tracker.entityId(name)?.let(::server)
    }

    override fun server(base: String, index: Int): VelocityProxyServerImpl? {
        return tracker.entityId(CloudId.create(base, index).name)?.let(::server)
    }

    override fun server(registeredServer: RegisteredServer): VelocityProxyServerImpl {
        return server(registeredServer.serverInfo.name)
            ?: throw IllegalStateException()
    }

    override fun servers(): Map<CloudId, VelocityProxyServerImpl> {
        return tracker.entities.mapValues { (id, entity) -> server(entity) }
    }

    override fun findAllServers(tags: Set<Key>): Collection<VelocityProxyServerImpl> {
        return tracker.entities.values.filter { it.tags.containsAll(tags) }.map { server(it) }
    }

    override fun findAnyServer(tags: Set<Key>): VelocityProxyServerImpl? {
        return findAllServers(tags).randomOrNull()
    }

    companion object {

        suspend fun create(
            entityService: CloudEntityService,
            proxy: VelocityProxyContextImpl,
            logger: Logger,
        ): Result<VelocityProxyInstanceServiceImpl> = runCatching {
            val tracker = entityService.createEntityTracker(
                CloudEntityCategories.SERVER,
                containsAll(InstanceTags.ONLINE),
                descriptor = "proxy-server-tracker"
            ).getOrElse {
                throw IllegalStateException("Failed to create server tracker", it)
            }

            VelocityProxyInstanceServiceImpl(tracker, proxy, logger)
        }
    }
}
