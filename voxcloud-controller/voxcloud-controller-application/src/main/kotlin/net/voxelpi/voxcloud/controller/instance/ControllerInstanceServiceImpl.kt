package net.voxelpi.voxcloud.controller.instance

import io.github.oshai.kotlinlogging.KotlinLogging
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.instance.CloudInstanceLifecycleState
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.cloud.api.link.protocol.cloudbound.CloudBoundInstanceLifecycleUpdatePacket
import net.voxelpi.voxcloud.cloud.api.link.protocol.proxybound.ProxyBoundRegisterServerPacket
import net.voxelpi.voxcloud.cloud.api.link.protocol.proxybound.ProxyBoundUnregisterServerPacket
import net.voxelpi.voxcloud.controller.CloudControllerImpl
import net.voxelpi.voxcloud.controller.api.instance.ControllerInstanceService
import net.voxelpi.voxcloud.controller.instance.proxy.ControllerProxyConfig
import net.voxelpi.voxcloud.controller.instance.proxy.ControllerProxyImpl
import net.voxelpi.voxcloud.controller.instance.proxy.ControllerProxyTemplate
import net.voxelpi.voxcloud.controller.instance.server.ControllerServerConfig
import net.voxelpi.voxcloud.controller.instance.server.ControllerServerImpl
import net.voxelpi.voxcloud.controller.instance.server.ControllerServerTemplate
import net.voxelpi.voxcloud.controller.instance.server.ServerPortAllocator
import java.util.UUID

class ControllerInstanceServiceImpl(
    private val controller: CloudControllerImpl,
    private val templateService: ControllerInstanceTemplateService,
) : ControllerInstanceService {

    private var proxy: ControllerProxyImpl? = null

    private val servers: MutableMap<UUID, ControllerServerImpl> = mutableMapOf()

    private val serverPortAllocator = ServerPortAllocator(controller.config.serverPorts)

    fun init() {
        controller.cloudLink.registerHandler { packet: CloudBoundInstanceLifecycleUpdatePacket ->
            updateInstanceLifecycle(packet.instanceId, packet.lifecycleState)
        }

        val proxyTemplate = templateService.proxyTemplate()
        if (proxyTemplate != null) {
            createProxy(proxyTemplate)
                .onSuccess {
                    val proxy = it
                    this.proxy = proxy
                    proxy.prepare()
                    proxy.start()
                }
                .onFailure {
                    logger.error(it) { "Failed to start proxy. ${it.localizedMessage}" }
                }
        } else {
            logger.warn { "Can't start a proxy instance, because template is missing" }
        }

        val lobbyTemplate = templateService.serverTemplate("lobby")
        if (lobbyTemplate != null) {
            createServer(CloudId.Indexed(UUID.randomUUID(), lobbyTemplate.id, 1), lobbyTemplate)
                .onSuccess {
                    val lobbyServer = it
                    servers[lobbyServer.id.uniqueId] = lobbyServer
                    lobbyServer.prepare()
                    lobbyServer.start()
                }
                .onFailure {
                    logger.error(it) { "Failed to start lobby server. ${it.localizedMessage}" }
                }
        } else {
            logger.warn { "Can't start a lobby instance, because template is missing" }
        }

        val survivalTemplate = templateService.serverTemplate("survival")
        if (survivalTemplate != null) {
            createServer(CloudId.Indexed(UUID.randomUUID(), survivalTemplate.id, 1), survivalTemplate)
                .onSuccess {
                    val survivalServer = it
                    servers[survivalServer.id.uniqueId] = survivalServer
                    survivalServer.prepare()
                    survivalServer.start()
                }
                .onFailure {
                    logger.error(it) { "Failed to start survival server. ${it.localizedMessage}" }
                }
        } else {
            logger.warn { "Can't start a survival instance, because template is missing" }
        }
    }

    internal fun updateInstanceLifecycle(instanceId: CloudId, lifecycleState: CloudInstanceLifecycleState) {
        val proxy = this.proxy
        if (proxy != null && instanceId.qualifier == proxy.id.qualifier) {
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
            if (proxy?.process?.alive == true) {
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
        val proxy = this.proxy
        if (proxy != null && id == proxy.id) {
            return proxy
        }
        return server(id)
    }

    override fun instance(uniqueId: UUID): ControllerInstanceImpl? {
        val proxy = this.proxy
        if (proxy != null && uniqueId == proxy.id.uniqueId) {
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
        val proxy = this.proxy
        if (proxy != null) {
            services.add(proxy)
        }
        return services
    }

    override fun instanceCount(): Int {
        return servers.size + 1
    }

    override fun proxy(): ControllerProxyImpl? {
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

    private fun createServer(serverId: CloudId, template: ControllerServerTemplate): Result<ControllerServerImpl> {
        val port = serverPortAllocator.allocatePort() ?: run {
            return Result.failure(Exception("Unable to allocate server port"))
        }
        val platform = template.application.artifact.platform
        if (platform !is InstancePlatform.Server) {
            return Result.failure(Exception("Unsupported server platform type: $platform"))
        }

        val config = ControllerServerConfig(
            serverId,
            platform,
            port,
        )

        return Result.success(
            ControllerServerImpl(
                controller,
                config,
                template,
                controller.workspace.tempInstancesDirectory.resolve(serverId.name),
            )
        )
    }

    private fun createProxy(template: ControllerProxyTemplate): Result<ControllerProxyImpl> {
        val platform = template.application.artifact.platform
        if (platform !is InstancePlatform.Proxy) {
            return Result.failure(Exception("Unsupported proxy platform type: $platform"))
        }

        val config = ControllerProxyConfig(
            platform,
            controller.config.port,
        )

        return Result.success(
            ControllerProxyImpl(
                controller,
                config,
                template,
                controller.workspace.tempInstancesDirectory.resolve(config.id.name),
            )
        )
    }

    companion object {
        private val logger = KotlinLogging.logger {}
    }
}
