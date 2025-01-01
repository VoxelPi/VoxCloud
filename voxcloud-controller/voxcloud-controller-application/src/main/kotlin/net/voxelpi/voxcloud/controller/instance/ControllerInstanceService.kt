package net.voxelpi.voxcloud.controller.instance

import io.github.oshai.kotlinlogging.KotlinLogging
import net.voxelpi.voxcloud.cloud.api.NetworkId
import net.voxelpi.voxcloud.cloud.api.instance.CloudInstanceLifecycleState
import net.voxelpi.voxcloud.cloud.api.instance.CloudInstanceService
import net.voxelpi.voxcloud.cloud.api.instance.proxy.CloudProxy
import net.voxelpi.voxcloud.cloud.api.link.protocol.cloudbound.CloudBoundServiceLifecycleUpdatePacket
import net.voxelpi.voxcloud.cloud.api.link.protocol.proxybound.ProxyBoundRegisterServerPacket
import net.voxelpi.voxcloud.cloud.api.link.protocol.proxybound.ProxyBoundUnregisterServerPacket
import net.voxelpi.voxcloud.controller.CloudControllerImpl
import net.voxelpi.voxcloud.controller.CloudControllerImpl.networkLink
import net.voxelpi.voxcloud.controller.CloudControllerImpl.serviceService
import net.voxelpi.voxcloud.controller.instance.proxy.ControllerProxy
import net.voxelpi.voxcloud.controller.instance.proxy.ControllerProxyConfig
import net.voxelpi.voxcloud.controller.instance.proxy.ControllerProxyPlatform
import net.voxelpi.voxcloud.controller.instance.server.ControllerServer
import net.voxelpi.voxcloud.controller.instance.server.ControllerServerConfig
import net.voxelpi.voxcloud.controller.instance.server.ControllerServerPlatform
import java.util.UUID
import kotlin.concurrent.thread

class ControllerInstanceService(
    private val cloud: CloudControllerImpl,
    private val templateService: ControllerInstanceTemplateService,
) : CloudInstanceService {

    private lateinit var proxy: ControllerProxy

    private val servers: MutableMap<NetworkId, ControllerServer> = mutableMapOf()

    fun init() {
        cloud.networkLink.registerHandler { packet: CloudBoundServiceLifecycleUpdatePacket ->
            updateServiceLifecycle(packet.service, packet.lifecycle)
        }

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

    internal fun updateServiceLifecycle(serviceId: NetworkId, lifecycleState: CloudInstanceLifecycleState) {
        if (serviceId.qualifier == proxy.serviceId.qualifier) {
            proxy.lifecycleState = lifecycleState
            logger.info { "Proxy is now ${lifecycleState.id}" }
            return
        }

        val server = server(serviceId)
        if (server != null) {
            server.lifecycleState = lifecycleState
            logger.info { "Server '${serviceId.name}' is now ${lifecycleState.id}" }

            // Register server on proxy.
            if (serviceService.proxy().process.alive) {
                when (lifecycleState) {
                    CloudInstanceLifecycleState.STARTING -> {}
                    CloudInstanceLifecycleState.STARTED -> networkLink.sendPacketToProxy(ProxyBoundRegisterServerPacket(server.serviceId, server.port))
                    CloudInstanceLifecycleState.STOPPING -> networkLink.sendPacketToProxy(ProxyBoundUnregisterServerPacket(server.serviceId))
                    CloudInstanceLifecycleState.STOPPED -> {}
                }
            }
            return
        }

        logger.warn { "Received lifecycle update from unknown service '${serviceId.name}'" }
    }

    override fun proxy(): ControllerProxy {
        return proxy
    }

    override fun servers(): Collection<ControllerServer> {
        return servers.values
    }

    fun server(serverId: NetworkId): ControllerServer? {
        return servers[serverId]
    }

    override fun server(templateId: String, index: Int): ControllerServer? {
        return servers.values.find { it.serviceId.name == "$templateId#$index" }
    }

    fun services(): Collection<ControllerInstance> {
        val services = mutableListOf<ControllerInstance>()
        services.addAll(servers.values)
        services.add(proxy)
        return services
    }

    fun serviceWithName(serviceName: String): ControllerInstance? {
        return services().find { it.serviceId.name == serviceName }
    }

    private fun createServer(serverId: NetworkId): ControllerServer {
        val config = ControllerServerConfig(
            serverId,
            ControllerServerPlatform.Paper,
            18081,
        )

        return ControllerServer(
            cloud,
            config,
            templateService.serverTemplate("lobby")!!,
            1,
            cloud.workspaceService.tempServicesDirectory.resolve(serverId.name),
            18081,
        )
    }

    private fun createProxy(): ControllerProxy {
        val config = ControllerProxyConfig(
            ControllerProxyPlatform.Velocity,
            cloud.config.port,
        )

        return ControllerProxy(
            cloud,
            config,
            templateService.proxyTemplate(),
            cloud.workspaceService.tempServicesDirectory.resolve(CloudProxy.SERVICE_NAME),
        )
    }

    companion object {
        private val logger = KotlinLogging.logger {}
    }
}
