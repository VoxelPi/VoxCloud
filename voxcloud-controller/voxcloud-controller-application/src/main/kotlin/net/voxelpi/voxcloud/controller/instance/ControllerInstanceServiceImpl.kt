package net.voxelpi.voxcloud.controller.instance

import io.github.oshai.kotlinlogging.KotlinLogging
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.instance.CloudInstanceLifecycleState
import net.voxelpi.voxcloud.cloud.api.link.protocol.cloudbound.CloudBoundInstanceLifecycleUpdatePacket
import net.voxelpi.voxcloud.cloud.api.link.protocol.proxybound.ProxyBoundRegisterServerPacket
import net.voxelpi.voxcloud.cloud.api.link.protocol.proxybound.ProxyBoundUnregisterServerPacket
import net.voxelpi.voxcloud.controller.CloudControllerImpl
import net.voxelpi.voxcloud.controller.api.instance.ControllerInstanceService
import net.voxelpi.voxcloud.controller.instance.proxy.ControllerProxyConfig
import net.voxelpi.voxcloud.controller.instance.proxy.ControllerProxyImpl
import net.voxelpi.voxcloud.controller.instance.proxy.ControllerProxyPlatform
import net.voxelpi.voxcloud.controller.instance.server.ControllerServerConfig
import net.voxelpi.voxcloud.controller.instance.server.ControllerServerImpl
import net.voxelpi.voxcloud.controller.instance.server.ControllerServerPlatform
import net.voxelpi.voxcloud.controller.instance.server.ControllerServerTemplate
import net.voxelpi.voxcloud.controller.instance.server.ServerPortAllocator
import java.util.UUID
import kotlin.concurrent.thread

class ControllerInstanceServiceImpl(
    private val cloud: CloudControllerImpl,
    private val templateService: ControllerInstanceTemplateService,
) : ControllerInstanceService {

    private lateinit var proxy: ControllerProxyImpl

    private val servers: MutableMap<UUID, ControllerServerImpl> = mutableMapOf()

    private val serverPortAllocator = ServerPortAllocator(cloud.config.serverPorts)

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
        val lobbyServer = createServer(CloudId.Indexed(UUID.randomUUID(), lobbyTemplate.id, 1), lobbyTemplate, ControllerServerPlatform.Paper)
        servers[lobbyServer.id.uniqueId] = lobbyServer
        lobbyServer.prepare()
        thread(start = true) {
            lobbyServer.start()
        }

        val survivalTemplate = templateService.serverTemplate("survival") ?: run {
            logger.warn { "Can't start a survival instance, because template is missing" }
            return
        }
        val survivalServer = createServer(CloudId.Indexed(UUID.randomUUID(), survivalTemplate.id, 1), survivalTemplate, ControllerServerPlatform.Fabric)
        servers[survivalServer.id.uniqueId] = survivalServer
        survivalServer.prepare()
        thread(start = true) {
            survivalServer.start()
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

    override fun instance(id: CloudId): ControllerInstanceImpl? {
        if (id == proxy.id) {
            return proxy
        }
        return server(id)
    }

    override fun instance(uniqueId: UUID): ControllerInstanceImpl? {
        if (uniqueId == proxy.id.uniqueId) {
            return proxy
        }
        return server(uniqueId)
    }

    override fun instance(name: String): ControllerInstanceImpl? {
        return instances().find { it.id.name == name }
    }

    override fun instance(base: String, index: Int): ControllerInstanceImpl? {
        return instance("$base#$index")
    }

    override fun instances(): Collection<ControllerInstanceImpl> {
        val services = mutableListOf<ControllerInstanceImpl>()
        services.addAll(servers.values)
        services.add(proxy)
        return services
    }

    override fun instanceCount(): Int {
        return servers.size + 1
    }

    override fun proxy(): ControllerProxyImpl {
        return proxy
    }

    override fun server(serverId: CloudId): ControllerServerImpl? {
        return servers[serverId.uniqueId]
    }

    override fun server(uniqueId: UUID): ControllerServerImpl? {
        return servers[uniqueId]
    }

    override fun server(name: String): ControllerServerImpl? {
        return servers.values.find { it.name == name }
    }

    override fun server(base: String, index: Int): ControllerServerImpl? {
        return server("$base#$index")
    }

    override fun servers(): Collection<ControllerServerImpl> {
        return servers.values
    }

    override fun serverCount(): Int {
        return servers.size
    }

    private fun createServer(serverId: CloudId, template: ControllerServerTemplate, platform: ControllerServerPlatform): ControllerServerImpl {
        val port = serverPortAllocator.allocatePort() ?: run {
            logger.error { "Unable to allocate server port" }
            throw RuntimeException("Unable to allocate server port")
        }

        val config = ControllerServerConfig(
            serverId,
            platform,
            port,
        )

        return ControllerServerImpl(
            cloud,
            config,
            template,
            cloud.workspaceService.tempInstancesDirectory.resolve(serverId.name),
        )
    }

    private fun createProxy(): ControllerProxyImpl {
        val config = ControllerProxyConfig(
            ControllerProxyPlatform.Velocity,
            cloud.config.port,
        )

        return ControllerProxyImpl(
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
