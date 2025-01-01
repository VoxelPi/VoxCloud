package net.voxelpi.voxcloud.proxy.velocity

import com.google.inject.Inject
import com.velocitypowered.api.event.PostOrder
import com.velocitypowered.api.event.Subscribe
import com.velocitypowered.api.event.player.PlayerChooseInitialServerEvent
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
import net.voxelpi.voxcloud.VoxCloudBuildParameters
import net.voxelpi.voxcloud.cloud.api.instance.CloudInstanceLifecycleState
import net.voxelpi.voxcloud.cloud.api.link.protocol.cloudbound.CloudBoundServiceLifecycleUpdatePacket
import net.voxelpi.voxcloud.cloud.api.link.protocol.proxybound.ProxyBoundMessagePacket
import net.voxelpi.voxcloud.cloud.api.link.protocol.proxybound.ProxyBoundRegisterServerPacket
import net.voxelpi.voxcloud.cloud.api.link.protocol.proxybound.ProxyBoundUnregisterServerPacket
import net.voxelpi.voxcloud.cloud.link.RabbitMQClient
import net.voxelpi.voxcloud.proxy.TetherProxyImpl
import net.voxelpi.voxcloud.proxy.link.RabbitMQProxyLink
import net.voxelpi.voxcloud.proxy.velocity.api.VelocityProxyTether
import net.voxelpi.voxcloud.proxy.velocity.api.player.VelocityPlayerService
import net.voxelpi.voxcloud.proxy.velocity.player.VelocityPlayerServiceImpl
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
) : VelocityProxyTether {

    private lateinit var configWrapper: ConfigurationWrapper<VelocityVoxCloudConfiguration>

    val config: VelocityVoxCloudConfiguration
        get() = configWrapper.config

    lateinit var pluginContainer: PluginContainer
        private set

    override lateinit var instance: TetherProxyImpl
        private set

    override lateinit var instancePlayerService: VelocityPlayerService
        private set

    lateinit var rabbitMQClient: RabbitMQClient

    lateinit var networkLink: RabbitMQProxyLink

    @Subscribe(order = PostOrder.FIRST)
    fun handle(event: ProxyInitializeEvent) {
        // Register platform implementation.
        VelocityProxyTether.register(this)

        instance = TetherProxyImpl()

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
                InetSocketAddress("localhost", packet.port),
            )
            proxy.registerServer(serverInfo)
            logger.info("Registered server ${packet.server.name}: $serverInfo")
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

        // Load services
        instancePlayerService = VelocityPlayerServiceImpl(proxy)

        networkLink.sendPacketToCloud(
            CloudBoundServiceLifecycleUpdatePacket(
                instance.serviceId,
                CloudInstanceLifecycleState.STARTED,
            )
        )
    }

    @Subscribe(order = PostOrder.LAST)
    fun handle(event: ProxyShutdownEvent) {
        networkLink.sendPacketToCloud(
            CloudBoundServiceLifecycleUpdatePacket(
                instance.serviceId,
                CloudInstanceLifecycleState.STOPPING,
            )
        )

        networkLink.stop()
        rabbitMQClient.disconnect()

        // Unregister platform implementation.
        VelocityProxyTether.unregister()
    }

    @Subscribe
    fun handle(event: PlayerChooseInitialServerEvent) {
        val lobby = proxy.getServer("lobby#1").getOrNull()
        event.setInitialServer(lobby)
    }
}
