package net.voxelpi.voxcloud.proxy.velocity

import com.velocitypowered.api.proxy.ProxyServer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import net.voxelpi.mclib.api.serialization.configurate.MCLibConfigurateSerializers
import net.voxelpi.mclib.api.storage.ConfigurateWrapper
import net.voxelpi.mclib.api.storage.ConfigurationWrapper
import net.voxelpi.mclib.proxy.velocity.api.dispatcher.VelocityCoroutineDispatcher
import net.voxelpi.voxcloud.cloud.CloudContextImpl
import net.voxelpi.voxcloud.cloud.cache.RedisCloudCache
import net.voxelpi.voxcloud.cloud.link.RabbitMQClient
import net.voxelpi.voxcloud.cloud.link.protocol.cloudbound.CloudBoundShutdownPacket
import net.voxelpi.voxcloud.cloud.link.protocol.proxybound.ProxyBoundReloadPacket
import net.voxelpi.voxcloud.cloud.vault.HikariCloudVault
import net.voxelpi.voxcloud.proxy.ProxyTetherImpl
import net.voxelpi.voxcloud.proxy.link.RabbitMQProxyCloudLink
import net.voxelpi.voxcloud.proxy.message.ProxyTetherMessageService
import net.voxelpi.voxcloud.proxy.velocity.api.VelocityCloudBridge
import net.voxelpi.voxcloud.proxy.velocity.api.VelocityProxyTether
import net.voxelpi.voxcloud.proxy.velocity.command.VelocityProxyCloudCommandService
import net.voxelpi.voxcloud.proxy.velocity.link.VelocityProxyHeartbeat
import net.voxelpi.voxcloud.tether.TetherOperationMode
import org.slf4j.Logger
import org.spongepowered.configurate.gson.GsonConfigurationLoader

class VelocityProxyTetherImpl(
    val plugin: VelocityProxyTetherPlugin,
    val minecraftProxy: ProxyServer,
    override val logger: Logger,
    mode: TetherOperationMode,
) : ProxyTetherImpl(mode), VelocityProxyTether {

    override val coroutineScope: CoroutineScope = CoroutineScope(SupervisorJob() + VelocityCoroutineDispatcher(minecraftProxy, plugin))

    private val configWrapper = ConfigurationWrapper.create<VelocityProxyTetherConfig>(
        plugin.dataDirectory.resolve("config.json"),
        GsonConfigurationLoader.builder(),
        listOf(MCLibConfigurateSerializers.serializers)
    )

    override val config: VelocityProxyTetherConfig
        get() = configWrapper.config

    override val lang: ConfigurateWrapper = ConfigurateWrapper.fromResource(
        plugin.dataDirectory.resolve("lang.json"),
        this::class.java.getResourceAsStream("/lang.json")!!,
        GsonConfigurationLoader.builder()
    )

    override val messageService: ProxyTetherMessageService = createMessageService()

    val rabbitMQClient: RabbitMQClient = RabbitMQClient("proxy", config.rabbitMQClient)

    override val link: RabbitMQProxyCloudLink = RabbitMQProxyCloudLink(id, rabbitMQClient, logger)

    override val cache: RedisCloudCache = RedisCloudCache(config.cache)

    override val vault: HikariCloudVault = HikariCloudVault(id)

    override val heartbeat: VelocityProxyHeartbeat = VelocityProxyHeartbeat(rabbitMQClient, config.heartbeat, id, logger, minecraftProxy, plugin)

    override val cloud: CloudContextImpl

    override val proxy: VelocityProxyContextImpl

    override val commandService: VelocityProxyCloudCommandService

    init {
        // Register cloud provider.
        VelocityCloudBridge.register(this)

        // Start RabbitMQ client.
        rabbitMQClient.connect().onFailure {
            logger.error("Failed to connect to cloud messaging broker")
            throw it
        }
        logger.info("Connected to cloud messaging broker")

        // Connect to the cloud cache.
        cache.connect().onFailure {
            logger.error("Failed to connect to cache database")
            throw it
        }
        logger.info("Connected to cloud cache database")

        // Connect to the cloud vault.
        vault.connect(config.vault).onFailure {
            logger.error("Failed to connect to vault database. ${it.message}")
            throw it
        }
        logger.info("Connected to cloud vault database")

        // Start cloud link.
        link.start().onFailure {
            logger.error("Failed to start proxy cloud link")
            throw it
        }
        logger.info("Started cloud link")

        // Start heartbeat.
        heartbeat.start()
        logger.info("Started heartbeat")

        // Register shutdown hook.
        link.registerCloudHandler { packet: CloudBoundShutdownPacket, _ ->
            logger.info("Received shutdown packet by cloud (${packet.reason}), stopping instance")
            minecraftProxy.shutdown()
        }

        // Create the cloud context.
        cloud = CloudContextImpl(cache, link, vault, coroutineScope)
        runBlocking { cloud.init() }
        logger.info("Created the cloud context")

        // Create the server context.
        proxy = runBlocking { VelocityProxyContextImpl.create(this@VelocityProxyTetherImpl, plugin, cloud, link, minecraftProxy, mode, logger) }.getOrThrow()
        logger.info("Created the paper server context")

        commandService = VelocityProxyCloudCommandService(this, plugin.pluginContainer, minecraftProxy)

        // Handle reload.
        link.registerHandler { _: ProxyBoundReloadPacket, _ ->
            coroutineScope.launch { reload() }
            logger.info("Reloaded configurations")
        }

        // Send lifecycle state update to cloud.
        runBlocking { proxy.markAsOnline() }
        logger.info("VoxCloud tether has been successfully started")
    }

    internal suspend fun destroy() {
        // Send lifecycle state update to cloud.
        proxy.markAsOffline()

        // Stop services.
        proxy.cleanup()
        cloud.cleanup()

        // Cleanup resources.
        heartbeat.stop()
        coroutineScope.cancel("Proxy shutdown")
        link.stop()
        rabbitMQClient.disconnect()
        cache.shutdown()
        vault.disconnect()

        // Unregister cloud provider.
        VelocityCloudBridge.unregister()
    }

    suspend fun reload() {
        proxy.reload()
    }
}
