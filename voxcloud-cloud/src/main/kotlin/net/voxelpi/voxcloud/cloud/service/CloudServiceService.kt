package net.voxelpi.voxcloud.cloud.service

import io.github.oshai.kotlinlogging.KotlinLogging
import net.voxelpi.voxcloud.cloud.VoxCloud
import net.voxelpi.voxcloud.cloud.service.proxy.CloudProxy
import net.voxelpi.voxcloud.cloud.service.proxy.CloudProxyConfig
import net.voxelpi.voxcloud.cloud.service.proxy.CloudProxyPlatform
import net.voxelpi.voxcloud.cloud.service.server.CloudServer
import net.voxelpi.voxcloud.cloud.service.server.CloudServerConfig
import net.voxelpi.voxcloud.cloud.service.server.CloudServerPlatform
import net.voxelpi.voxcloud.network.api.NetworkId
import net.voxelpi.voxcloud.network.api.service.NetworkServiceService
import net.voxelpi.voxcloud.network.api.service.proxy.NetworkProxy
import java.util.UUID
import kotlin.concurrent.thread

class CloudServiceService(
    private val cloud: VoxCloud,
    private val templateService: CloudServiceTemplateService,
) : NetworkServiceService {

    private lateinit var proxy: CloudProxy

    private val servers: MutableMap<NetworkId, CloudServer> = mutableMapOf()

    fun init() {
        proxy = createProxy()
        proxy.prepare()
        thread(start = true) {
            proxy.start()
        }

        val lobbyTemplate = templateService.serverTemplate("lobby") ?: run {
            logger.warn { "Can't start a lobby service, because template is missing" }
            return
        }
        val server = createServer(NetworkId.Indexed(UUID.randomUUID(), lobbyTemplate.id, 1))
        servers[server.serviceId] = server
        server.prepare()
        thread(start = true) {
            server.start()
        }
    }

    override fun proxy(): CloudProxy {
        return proxy
    }

    override fun servers(): Collection<CloudServer> {
        return servers.values
    }

    fun server(serverId: NetworkId): CloudServer? {
        return servers[serverId]
    }

    override fun server(templateId: String, index: Int): CloudServer? {
        return servers.values.find { it.serviceId.name == "$templateId#$index" }
    }

    fun services(): Collection<CloudService> {
        val services = mutableListOf<CloudService>()
        services.addAll(servers.values)
        services.add(proxy)
        return services
    }

    fun serviceWithName(serviceName: String): CloudService? {
        return services().find { it.serviceId.name == serviceName }
    }

    private fun createServer(serverId: NetworkId): CloudServer {
        val config = CloudServerConfig(
            serverId,
            CloudServerPlatform.Paper,
            18081,
        )

        return CloudServer(
            cloud,
            config,
            templateService.serverTemplate("lobby")!!,
            1,
            cloud.workspaceService.tempServicesDirectory.resolve(serverId.name),
            18081,
        )
    }

    private fun createProxy(): CloudProxy {
        val config = CloudProxyConfig(
            CloudProxyPlatform.Velocity,
            cloud.config.port,
        )

        return CloudProxy(
            cloud,
            config,
            templateService.proxyTemplate(),
            cloud.workspaceService.tempServicesDirectory.resolve(NetworkProxy.SERVICE_NAME),
        )
    }

    companion object {
        private val logger = KotlinLogging.logger {}
    }
}
