package net.voxelpi.voxcloud.proxy.velocity

import com.velocitypowered.api.proxy.ProxyServer
import net.voxelpi.mclib.api.serialization.configurate.MCLibConfigurateSerializers
import net.voxelpi.mclib.api.storage.ConfigurationWrapper
import net.voxelpi.voxcloud.cloud.api.instance.CloudInstanceLifecycleState
import net.voxelpi.voxcloud.cloud.api.instance.CloudInstanceService
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.cloud.api.instance.proxy.CloudProxy
import net.voxelpi.voxcloud.cloud.api.link.protocol.controllerbound.ControllerBoundInstanceLifecycleUpdatePacket
import net.voxelpi.voxcloud.cloud.api.link.protocol.proxybound.ProxyBoundMessagePacket
import net.voxelpi.voxcloud.cloud.cache.RedisCloudCache
import net.voxelpi.voxcloud.cloud.link.RabbitMQClient
import net.voxelpi.voxcloud.cloud.user.profile.MinecraftProfileProviderImpl
import net.voxelpi.voxcloud.cloud.vault.HikariCloudVault
import net.voxelpi.voxcloud.proxy.ProxyTetherImpl
import net.voxelpi.voxcloud.proxy.TetherProxyImpl
import net.voxelpi.voxcloud.proxy.link.RabbitMQProxyLink
import net.voxelpi.voxcloud.proxy.velocity.api.VelocityProxyTether
import net.voxelpi.voxcloud.proxy.velocity.api.player.VelocityPlayerService
import net.voxelpi.voxcloud.proxy.velocity.command.VelocityVoxCloudCommandService
import net.voxelpi.voxcloud.proxy.velocity.link.VelocityProxyHeartbeat
import net.voxelpi.voxcloud.proxy.velocity.player.VelocityPlayerServiceImpl
import net.voxelpi.voxcloud.proxy.velocity.server.VelocityProxyServerRegistryImpl
import org.slf4j.Logger
import org.spongepowered.configurate.gson.GsonConfigurationLoader

class VelocityProxyTetherImpl(
    private val plugin: VelocityProxyTetherPlugin,
    private val proxy: ProxyServer,
    private val logger: Logger,
) : ProxyTetherImpl(), VelocityProxyTether {

    private val configWrapper = ConfigurationWrapper.create<VelocityProxyTetherConfiguration>(
        plugin.dataDirectory.resolve("config.json"),
        GsonConfigurationLoader.builder(),
        listOf(MCLibConfigurateSerializers.serializers)
    )

    val config: VelocityProxyTetherConfiguration
        get() = configWrapper.config

    override val instance: CloudProxy

    val rabbitMQClient: RabbitMQClient

    override val cloudLink: RabbitMQProxyLink

    override val cloudCache: RedisCloudCache = RedisCloudCache(config.cache)

    override val cloudVault: HikariCloudVault = HikariCloudVault()

    override val heartbeat: VelocityProxyHeartbeat

    override val serverRegistry: VelocityProxyServerRegistryImpl

    override val instancePlayerService: VelocityPlayerService

    override val instanceService: CloudInstanceService
        get() = TODO("Not yet implemented")

    override val minecraftProfileProvider: MinecraftProfileProviderImpl = MinecraftProfileProviderImpl(cloudVault)

    private val pingService: PingService

    private val commandService: VelocityVoxCloudCommandService

    init {
        // Register platform implementation.
        VelocityProxyTether.register(this)

        instance = TetherProxyImpl(id, InstancePlatform.Proxy.Velocity)

        // Start RabbitMQ client.
        rabbitMQClient = RabbitMQClient("proxy", config.rabbitMQClient)
        rabbitMQClient.connect().onFailure {
            logger.error("Failed to connect to RabbitMQ server")
            throw it
        }
        logger.info("Connected to RabbitMQ server")

        // Start cloud link.
        cloudLink = RabbitMQProxyLink(rabbitMQClient, logger)
        cloudLink.registerHandler { packet: ProxyBoundMessagePacket ->
            logger.info("Received message via link: '${packet.message}'")
        }
        cloudLink.start().onFailure {
            logger.error("Failed to start proxy cloud link")
            throw it
        }
        logger.info("Started cloud link")

        // Connect to the cloud cache.
        cloudCache.connect().onFailure {
            logger.error("Failed to connect to cache database")
            throw it
        }
        logger.info("Connected to cloud cache database")

        // Connect to the cloud vault.
        cloudVault.connect(config.vault).onFailure {
            logger.error("Failed to connect to vault database. ${it.message}")
            throw it
        }
        logger.info("Connected to cloud vault database")

        // Start heartbeat.
        heartbeat = VelocityProxyHeartbeat(rabbitMQClient, config.heartbeat, id, logger, proxy, plugin)
        heartbeat.start()

        // Load services
        instancePlayerService = VelocityPlayerServiceImpl(proxy, plugin)
        serverRegistry = VelocityProxyServerRegistryImpl(proxy, cloudLink, logger)

        pingService = PingService(proxy, plugin)
        commandService = VelocityVoxCloudCommandService(this, plugin.pluginContainer, proxy)

        // Send lifecycle state update to cloud.
        cloudLink.sendPacketToController(
            ControllerBoundInstanceLifecycleUpdatePacket(
                instance.id,
                CloudInstanceLifecycleState.STARTED,
            )
        )
    }

    internal fun destroy() {
        // Send lifecycle state update to cloud.
        cloudLink.sendPacketToController(
            ControllerBoundInstanceLifecycleUpdatePacket(
                instance.id,
                CloudInstanceLifecycleState.STOPPING,
            )
        )

        // Stop services.
        heartbeat.stop()
        cloudLink.stop()
        rabbitMQClient.disconnect()
        cloudCache.shutdown()
        cloudVault.disconnect()

        // Unregister platform implementation.
        VelocityProxyTether.unregister()
    }
}
