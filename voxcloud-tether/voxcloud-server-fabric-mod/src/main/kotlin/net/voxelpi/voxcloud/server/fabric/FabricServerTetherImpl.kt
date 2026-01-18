package net.voxelpi.voxcloud.server.fabric

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.runBlocking
import net.kyori.adventure.text.logger.slf4j.ComponentLogger
import net.minecraft.server.MinecraftServer
import net.voxelpi.mclib.api.serialization.configurate.MCLibConfigurateSerializers
import net.voxelpi.mclib.api.storage.ConfigurateWrapper
import net.voxelpi.mclib.api.storage.ConfigurationWrapper
import net.voxelpi.voxcloud.cloud.CloudContextImpl
import net.voxelpi.voxcloud.cloud.cache.RedisCloudCache
import net.voxelpi.voxcloud.cloud.link.RabbitMQClient
import net.voxelpi.voxcloud.cloud.link.protocol.cloudbound.CloudBoundShutdownPacket
import net.voxelpi.voxcloud.cloud.vault.HikariCloudVault
import net.voxelpi.voxcloud.server.ServerTetherImpl
import net.voxelpi.voxcloud.server.fabric.api.FabricCloudBridge
import net.voxelpi.voxcloud.server.fabric.api.FabricServerTether
import net.voxelpi.voxcloud.server.fabric.link.FabricServerHeartbeat
import net.voxelpi.voxcloud.server.link.RabbitMQServerCloudLink
import net.voxelpi.voxcloud.server.message.ServerTetherMessageService
import net.voxelpi.voxcloud.tether.TetherOperationMode
import org.spongepowered.configurate.gson.GsonConfigurationLoader

class FabricServerTetherImpl(
    private val minecraftServer: MinecraftServer,
    private val mod: FabricServerTetherMod,
    mode: TetherOperationMode,
) : ServerTetherImpl(mode), FabricServerTether {

    override val coroutineScope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val configWrapper: ConfigurationWrapper<FabricServerTetherConfig> = ConfigurationWrapper.create(
        mod.configDirectory.resolve("config.json"),
        GsonConfigurationLoader.builder(),
        listOf(MCLibConfigurateSerializers.serializers),
    )

    override val config: FabricServerTetherConfig
        get() = configWrapper.config

    override val lang: ConfigurateWrapper = ConfigurateWrapper.fromResource(
        mod.configDirectory.resolve("lang.json"),
        this::class.java.getResourceAsStream("/lang.json")!!,
        GsonConfigurationLoader.builder(),
    )

    override val messageService: ServerTetherMessageService = createMessageService()

    val rabbitMQClient: RabbitMQClient = RabbitMQClient("server-$id", config.rabbitMQClient)

    override val link: RabbitMQServerCloudLink = RabbitMQServerCloudLink(id, rabbitMQClient, logger)

    override val cache: RedisCloudCache = RedisCloudCache(config.cache)

    override val vault: HikariCloudVault = HikariCloudVault(id)

    override val heartbeat: FabricServerHeartbeat = FabricServerHeartbeat(rabbitMQClient, config.heartbeat, id, logger, minecraftServer)

    override val cloud: CloudContextImpl

    override val server: FabricServerContextImpl

    val logger: ComponentLogger
        get() = mod.logger

    override val port: Int
        get() = minecraftServer.port

    init {
        // Register cloud provider.
        FabricCloudBridge.register(this)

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
            logger.error("Failed to start server cloud link")
            throw it
        }
        logger.info("Started cloud link")

        // Start heartbeat.
        heartbeat.start()
        logger.info("Started heartbeat")

        // Register shutdown hook.
        link.registerCloudHandler { packet: CloudBoundShutdownPacket, _ ->
            logger.info("Received shutdown packet by cloud (${packet.reason}), stopping instance")
            minecraftServer.stopServer()
        }

        // Create the cloud context.
        cloud = CloudContextImpl(cache, link, vault, coroutineScope)
        runBlocking { cloud.init() }
        logger.info("Created the cloud context")

        // Create the server context.
        server = runBlocking { FabricServerContextImpl.create(this@FabricServerTetherImpl, cloud, link, minecraftServer, mode) }.getOrThrow()
        logger.info("Created the paper server context")

        // Send lifecycle state update to cloud.
        runBlocking { server.markAsOnline() }
        logger.info("VoxCloud tether has been successfully started")
    }

    internal suspend fun destroy() {
        // Send lifecycle state update to cloud.
        server.markAsOffline()

        // Stop services.
        server.cleanup()
        cloud.cleanup()

        // Cleanup resources.
        heartbeat.stop()
        coroutineScope.cancel("Server shutdown")
        link.stop()
        rabbitMQClient.disconnect()
        cache.shutdown()
        vault.disconnect()

        // Unregister cloud provider.
        FabricCloudBridge.unregister()
    }
}
