package net.voxelpi.voxcloud.cloud

import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import net.voxelpi.event.EventScope
import net.voxelpi.event.eventScope
import net.voxelpi.mclib.api.serialization.configurate.MCLibConfigurateSerializers
import net.voxelpi.mclib.api.storage.ConfigurationWrapper
import net.voxelpi.voxcloud.cloud.application.CloudApplicationService
import net.voxelpi.voxcloud.cloud.command.CloudCommandManager
import net.voxelpi.voxcloud.cloud.console.CloudConsole
import net.voxelpi.voxcloud.cloud.coroutine.CloudDispatcher
import net.voxelpi.voxcloud.cloud.link.RabbitMQCloudLink
import net.voxelpi.voxcloud.cloud.service.CloudServiceService
import net.voxelpi.voxcloud.cloud.service.CloudServiceTemplateService
import net.voxelpi.voxcloud.cloud.service.server.CloudServer
import net.voxelpi.voxcloud.network.api.link.protocol.cloudbound.CloudBoundMessagePacket
import net.voxelpi.voxcloud.network.api.link.protocol.cloudbound.CloudBoundServiceLifecycleUpdatePacket
import net.voxelpi.voxcloud.network.api.link.protocol.proxybound.ProxyBoundMessagePacket
import net.voxelpi.voxcloud.network.api.link.protocol.proxybound.ProxyBoundRegisterServerPacket
import net.voxelpi.voxcloud.network.api.link.protocol.proxybound.ProxyBoundUnregisterServerPacket
import net.voxelpi.voxcloud.network.api.service.ServiceLifecycle
import net.voxelpi.voxcloud.network.link.RabbitMQClient
import org.spongepowered.configurate.gson.GsonConfigurationLoader
import kotlin.system.exitProcess

object VoxCloud {

    private val logger = KotlinLogging.logger {}

    val workspaceService = VoxCloudWorkspaceService()

    private val configWrapper = ConfigurationWrapper.create<VoxCloudConfiguration>(
        workspaceService.configDirectory.resolve("config.json"),
        GsonConfigurationLoader.builder(),
        listOf(MCLibConfigurateSerializers.serializers),
    )

    val config: VoxCloudConfiguration
        get() = configWrapper.config

    private val coroutineDispatcher = CloudDispatcher()
    val coroutineScope = CoroutineScope(SupervisorJob() + coroutineDispatcher)

    val eventScope: EventScope = eventScope()

    val applicationService = CloudApplicationService(this)

    val serviceGroupService = CloudServiceTemplateService(this)

    val serviceService = CloudServiceService(this, serviceGroupService)

    private val commandManager = CloudCommandManager(this)

    val console = CloudConsole(this, commandManager)

    val rabbitMQClient = RabbitMQClient("cloud", config.rabbitMQClient)

    val networkLink: RabbitMQCloudLink = RabbitMQCloudLink(rabbitMQClient)

    fun start() {
        console.start()
        console.printHeader()

        logger.info { "Starting cloud..." }

        workspaceService.setup()

        rabbitMQClient.connect().onFailure {
            logger.error(it) { "Failed to connect to RabbitMQ server" }

            workspaceService.cleanup()
            exitProcess(1)
        }

        networkLink.registerHandler { packet: CloudBoundMessagePacket ->
            logger.info { "Received message via link: '${packet.message}'" }
            networkLink.sendPacketToProxy(ProxyBoundMessagePacket("Hello, from the cloud!"))
        }
        networkLink.registerHandler { packet: CloudBoundServiceLifecycleUpdatePacket ->
            logger.info { "Service '${packet.service.name}' is now '${packet.lifecycle.id}'" }

            // Register server on proxy.
            if (serviceService.proxy().process.alive) {
                val server = serviceService.server(packet.service)
                if (server != null) {
                    logger.info { "Forwarding info to proxy" }
                    when (packet.lifecycle) {
                        ServiceLifecycle.STARTING -> {}
                        ServiceLifecycle.STARTED -> networkLink.sendPacketToProxy(ProxyBoundRegisterServerPacket(server.serviceId, server.port))
                        ServiceLifecycle.STOPPING -> networkLink.sendPacketToProxy(ProxyBoundUnregisterServerPacket(server.serviceId))
                        ServiceLifecycle.STOPPED -> {}
                    }
                }
            }
        }
        networkLink.start().onFailure {
            logger.error(it) { "Failed to start network link" }

            rabbitMQClient.disconnect()
            workspaceService.cleanup()
            exitProcess(1)
        }

        serviceGroupService.load().onFailure {
            return
        }

        serviceService.init()

        while (true) {
            coroutineDispatcher.executor.runTasks()
            Thread.sleep(10)
        }
    }

    fun stop() {
        serviceService.proxy().stop()
        serviceService.servers().forEach(CloudServer::stop)
        workspaceService.cleanup()
        networkLink.stop()
        rabbitMQClient.disconnect()
        logger.info { "Finished shutdown" }
        exitProcess(0)
    }
}
