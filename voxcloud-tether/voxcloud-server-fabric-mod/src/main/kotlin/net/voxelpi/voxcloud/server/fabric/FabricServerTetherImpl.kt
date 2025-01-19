package net.voxelpi.voxcloud.server.fabric

import net.kyori.adventure.text.logger.slf4j.ComponentLogger
import net.minecraft.server.MinecraftServer
import net.voxelpi.mclib.api.serialization.configurate.MCLibConfigurateSerializers
import net.voxelpi.mclib.api.storage.ConfigurationWrapper
import net.voxelpi.voxcloud.cloud.api.instance.CloudInstanceLifecycleState
import net.voxelpi.voxcloud.cloud.api.instance.CloudInstanceService
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.cloud.api.instance.server.CloudServer
import net.voxelpi.voxcloud.cloud.api.link.protocol.controllerbound.ControllerBoundInstanceLifecycleUpdatePacket
import net.voxelpi.voxcloud.cloud.api.link.protocol.serverbound.ServerBoundMessagePacket
import net.voxelpi.voxcloud.cloud.api.user.profile.MinecraftProfileProvider
import net.voxelpi.voxcloud.cloud.cache.RedisCloudCache
import net.voxelpi.voxcloud.cloud.link.RabbitMQClient
import net.voxelpi.voxcloud.cloud.user.profile.MinecraftProfileProviderImpl
import net.voxelpi.voxcloud.cloud.vault.HikariCloudVault
import net.voxelpi.voxcloud.server.ServerTetherImpl
import net.voxelpi.voxcloud.server.TetherServerImpl
import net.voxelpi.voxcloud.server.fabric.api.FabricServerTether
import net.voxelpi.voxcloud.server.fabric.link.FabricServerHeartbeat
import net.voxelpi.voxcloud.server.fabric.player.FabricPlayerServiceImpl
import net.voxelpi.voxcloud.server.link.RabbitMQServerLink
import org.spongepowered.configurate.gson.GsonConfigurationLoader

class FabricServerTetherImpl(
    private val server: MinecraftServer,
    private val mod: FabricServerTetherMod,
) : ServerTetherImpl(), FabricServerTether {

    private val configWrapper: ConfigurationWrapper<FabricServerTetherConfiguration> = ConfigurationWrapper.create(
        mod.configDirectory.resolve("config.json"),
        GsonConfigurationLoader.builder(),
        listOf(MCLibConfigurateSerializers.serializers),
    )

    val config: FabricServerTetherConfiguration
        get() = configWrapper.config

    override val instance: CloudServer

    val rabbitMQClient: RabbitMQClient

    override val cloudLink: RabbitMQServerLink

    override val cloudCache: RedisCloudCache = RedisCloudCache(config.cache)

    override val cloudVault: HikariCloudVault = HikariCloudVault()

    override val heartbeat: FabricServerHeartbeat

    override val instancePlayerService: FabricPlayerServiceImpl

    override val instanceService: CloudInstanceService
        get() = TODO("Not yet implemented")

    override val minecraftProfileProvider: MinecraftProfileProvider = MinecraftProfileProviderImpl(cloudVault)

    val logger: ComponentLogger
        get() = mod.logger

    init {
        // Register platform implementation.
        FabricServerTether.register(this)

        // Create tether server instance.
        instance = TetherServerImpl(id, InstancePlatform.Server.Fabric)

        // Start RabbitMQ client.
        rabbitMQClient = RabbitMQClient("server-${instance.id}", config.rabbitMQClient)
        rabbitMQClient.connect().onFailure {
            logger.error("Failed to connect to RabbitMQ server")
            throw it
        }
        logger.info("Connected to RabbitMQ server")

        // Start cloud link.
        cloudLink = RabbitMQServerLink(rabbitMQClient, instance.id, logger)
        cloudLink.registerHandler { packet: ServerBoundMessagePacket ->
            logger.info("Received message via link: '${packet.message}'")
        }
        cloudLink.start().onFailure {
            logger.error("Failed to start server cloud link")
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
        heartbeat = FabricServerHeartbeat(rabbitMQClient, config.heartbeat, id, logger, server)
        heartbeat.start()

        // Create instance services.
        instancePlayerService = FabricPlayerServiceImpl()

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
        FabricServerTether.unregister()
    }
}
