package net.voxelpi.voxcloud.platform.proxy.velocity

import com.google.inject.Inject
import com.velocitypowered.api.event.PostOrder
import com.velocitypowered.api.event.Subscribe
import com.velocitypowered.api.event.proxy.ProxyInitializeEvent
import com.velocitypowered.api.event.proxy.ProxyShutdownEvent
import com.velocitypowered.api.plugin.Dependency
import com.velocitypowered.api.plugin.Plugin
import com.velocitypowered.api.plugin.PluginContainer
import com.velocitypowered.api.plugin.annotation.DataDirectory
import com.velocitypowered.api.proxy.ProxyServer
import com.velocitypowered.api.proxy.server.ServerInfo
import net.voxelpi.mclib.api.serialization.configurate.MCLibConfigurateSerializers
import net.voxelpi.mclib.api.storage.ConfigurationWrapper
import net.voxelpi.platform.proxy.link.RabbitMQProxyLink
import net.voxelpi.voxcloud.VoxCloudBuildParameters
import net.voxelpi.voxcloud.network.api.NetworkId
import net.voxelpi.voxcloud.network.api.link.protocol.cloudbound.CloudBoundMessagePacket
import net.voxelpi.voxcloud.network.api.link.protocol.cloudbound.CloudBoundServiceLifecycleUpdatePacket
import net.voxelpi.voxcloud.network.api.link.protocol.proxybound.ProxyBoundMessagePacket
import net.voxelpi.voxcloud.network.api.link.protocol.proxybound.ProxyBoundRegisterServerPacket
import net.voxelpi.voxcloud.network.api.link.protocol.proxybound.ProxyBoundUnregisterServerPacket
import net.voxelpi.voxcloud.network.api.service.ServiceLifecycle
import net.voxelpi.voxcloud.network.api.service.proxy.NetworkProxy
import net.voxelpi.voxcloud.network.link.RabbitMQClient
import net.voxelpi.voxcloud.platform.proxy.velocity.api.VoxCloudVelocityPlatform
import net.voxelpi.voxcloud.platform.proxy.velocity.api.player.VelocityPlayerService
import net.voxelpi.voxcloud.platform.proxy.velocity.player.VelocityPlayerServiceImpl
import org.slf4j.Logger
import org.spongepowered.configurate.gson.GsonConfigurationLoader
import java.net.InetSocketAddress
import java.nio.file.Path
import kotlin.io.path.notExists
import kotlin.jvm.optionals.getOrNull

@Plugin(
    id = "voxcloud",
    name = "VoxCloud",
    version = VoxCloudBuildParameters.VERSION,
    description = "The VoxCloud platform implementation for Velocity",
    authors = ["VoxelPi"],
    dependencies = [Dependency(id = "luckperms", optional = true), Dependency(id = "mclib")]
)
class VelocityVoxCloudPlugin @Inject constructor(
    val proxy: ProxyServer,
    val logger: Logger,
    @DataDirectory val dataDirectory: Path,
) : VoxCloudVelocityPlatform {

    private lateinit var configWrapper: ConfigurationWrapper<VelocityVoxCloudConfiguration>

    val config: VelocityVoxCloudConfiguration
        get() = configWrapper.config

    lateinit var pluginContainer: PluginContainer
        private set

    lateinit var serviceId: NetworkId

    override val service: NetworkProxy
        get() = TODO("Not yet implemented")

    override lateinit var platformPlayerService: VelocityPlayerService
        private set

    lateinit var rabbitMQClient: RabbitMQClient

    lateinit var networkLink: RabbitMQProxyLink

    private var sendTime: Long = 0

    @Subscribe(order = PostOrder.FIRST)
    fun handle(event: ProxyInitializeEvent) {
        // Register platform implementation.
        VoxCloudVelocityPlatform.register(this)

        serviceId = NetworkId.fromQualifier(System.getenv("voxcloud_service_qualifier"))

        if (dataDirectory.resolve("config.json").notExists()) {
            logger.error("Config file does not exist")
            return
        }
        try {
            configWrapper = ConfigurationWrapper.create(
                dataDirectory.resolve("config.json"),
                GsonConfigurationLoader.builder(),
                listOf(MCLibConfigurateSerializers.serializers)
            )
        } catch (exception: Throwable) {
            logger.error("Unable to load config", exception)
            return
        }

        // Load plugin meta data.
        pluginContainer = proxy.pluginManager.fromInstance(this).get()

        // Start RabbitMQ client.
        rabbitMQClient = RabbitMQClient("proxy", config.rabbitMQClient)
        rabbitMQClient.connect().onFailure {
            logger.error("Failed to connect to RabbitMQ server")
        }

        // Start network link.
        networkLink = RabbitMQProxyLink(rabbitMQClient, logger)
        networkLink.registerHandler { packet: ProxyBoundMessagePacket ->
            logger.info("Received message via link: '${packet.message}'")
            logger.info("Duration was ${(System.nanoTime() - sendTime) / 1000.0} microseconds")
        }
        networkLink.registerHandler { packet: ProxyBoundRegisterServerPacket ->
            // Check if a server with that name already exists.
            if (proxy.getServer(packet.server.name).isPresent) {
                logger.warn("Trying to register already existing server ${packet.server.name}")
                return@registerHandler
            }

            // Register the server.
            val serverInfo = ServerInfo(
                packet.server.name,
                InetSocketAddress(proxy.boundAddress.address, packet.port),
            )
            proxy.registerServer(serverInfo)
            logger.info("Registered server ${packet.server.name}")
        }
        networkLink.registerHandler { packet: ProxyBoundUnregisterServerPacket ->
            // Check that a server with that name exists.
            val server = proxy.getServer(packet.server.name).getOrNull() ?: run {
                logger.warn("Trying to unregister non existent server ${packet.server.name}")
                return@registerHandler
            }

            // Unregister the server.
            proxy.unregisterServer(server.serverInfo)
            logger.info("Unregistered server ${packet.server.name}")
        }
        networkLink.start().onFailure {
            logger.error("Failed to start proxy network link")
        }
        sendTime = System.nanoTime()
        networkLink.sendPacketToCloud(CloudBoundMessagePacket("Hello, from the proxy!"))
        logger.info("Send message to cloud")

        // Load services
        platformPlayerService = VelocityPlayerServiceImpl(proxy)

        networkLink.sendPacketToCloud(
            CloudBoundServiceLifecycleUpdatePacket(
                serviceId,
                ServiceLifecycle.STARTED,
            )
        )
    }

    @Subscribe(order = PostOrder.LAST)
    fun handle(event: ProxyShutdownEvent) {
        networkLink.sendPacketToCloud(
            CloudBoundServiceLifecycleUpdatePacket(
                serviceId,
                ServiceLifecycle.STOPPING,
            )
        )

        networkLink.stop()
        rabbitMQClient.disconnect()

        // Unregister platform implementation.
        VoxCloudVelocityPlatform.unregister()
    }
}
