package net.voxelpi.voxcloud.controller.instance

import io.github.oshai.kotlinlogging.KotlinLogging
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.instance.CloudInstanceLifecycleState
import net.voxelpi.voxcloud.cloud.api.instance.CloudInstanceService
import net.voxelpi.voxcloud.cloud.api.link.protocol.cloudbound.CloudBoundInstanceLifecycleUpdatePacket
import net.voxelpi.voxcloud.cloud.api.link.protocol.proxybound.ProxyBoundRegisterServerPacket
import net.voxelpi.voxcloud.cloud.api.link.protocol.proxybound.ProxyBoundUnregisterServerPacket
import net.voxelpi.voxcloud.controller.CloudControllerImpl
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

    private val servers: MutableMap<CloudId, ControllerServer> = mutableMapOf()

    fun init() {
        cloud.cloudLink.registerHandler { packet: CloudBoundInstanceLifecycleUpdatePacket ->
            updateInstanceLifecycle(packet.instanceId, packet.lifecycleState)
        }

        proxy = createProxy()
        proxy.prepare()
        thread(start = true) {
            proxy.start()
        }

        val lobbyTemplate = templateService.serverTemplate("lobby") ?: run {
            logger.warn { "Can't start a lobby instance, because template is missing" }
            return
        }
        val server = createServer(CloudId.Indexed(UUID.randomUUID(), lobbyTemplate.id, 1))
        servers[server.id] = server
        server.prepare()
        thread(start = true) {
            server.start()
        }
    }

    internal fun updateInstanceLifecycle(instanceId: CloudId, lifecycleState: CloudInstanceLifecycleState) {
        if (instanceId.qualifier == proxy.id.qualifier) {
            proxy.lifecycleState = lifecycleState
            proxy.lastHeartbeatTime = System.currentTimeMillis()
            logger.info { "Proxy is now ${lifecycleState.id}" }
            return
        }

        val server = server(instanceId)
        if (server != null) {
            server.lifecycleState = lifecycleState
            server.lastHeartbeatTime = System.currentTimeMillis()
            logger.info { "Server '${instanceId.name}' is now ${lifecycleState.id}" }

            // Register server on proxy.
            if (CloudControllerImpl.instanceService.proxy().process.alive) {
                when (lifecycleState) {
                    CloudInstanceLifecycleState.STARTING -> {}
                    CloudInstanceLifecycleState.STARTED -> CloudControllerImpl.cloudLink.sendPacketToProxy(ProxyBoundRegisterServerPacket(server.id, server.port))
                    CloudInstanceLifecycleState.STOPPING -> CloudControllerImpl.cloudLink.sendPacketToProxy(ProxyBoundUnregisterServerPacket(server.id))
                    CloudInstanceLifecycleState.STOPPED -> {}
                }
            }
            return
        }

        logger.warn { "Received lifecycle update from unknown instance '${instanceId.name}'" }
    }

    override fun instance(id: CloudId): ControllerInstance? {
        if (id == proxy.id) {
            return proxy
        }
        return server(id)
    }

    override fun proxy(): ControllerProxy {
        return proxy
    }

    override fun servers(): Collection<ControllerServer> {
        return servers.values
    }

    fun server(serverId: CloudId): ControllerServer? {
        return servers[serverId]
    }

    override fun server(templateId: String, index: Int): ControllerServer? {
        return servers.values.find { it.id.name == "$templateId#$index" }
    }

    fun instances(): Collection<ControllerInstance> {
        val services = mutableListOf<ControllerInstance>()
        services.addAll(servers.values)
        services.add(proxy)
        return services
    }

    fun instanceWithName(name: String): ControllerInstance? {
        return instances().find { it.id.name == name }
    }

    private fun createServer(serverId: CloudId): ControllerServer {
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
            cloud.workspaceService.tempInstancesDirectory.resolve(serverId.name),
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
            cloud.workspaceService.tempInstancesDirectory.resolve(config.id.name),
        )
    }

    companion object {
        private val logger = KotlinLogging.logger {}
    }
}
