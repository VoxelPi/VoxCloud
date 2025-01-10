package net.voxelpi.voxcloud.server.fabric

import net.voxelpi.voxcloud.cloud.cache.RedisCloudCache
import net.voxelpi.voxcloud.cloud.link.Heartbeat
import net.voxelpi.voxcloud.cloud.link.RabbitMQClient
import net.voxelpi.voxcloud.cloud.vault.HikariCloudVault
import org.spongepowered.configurate.objectmapping.ConfigSerializable
import org.spongepowered.configurate.objectmapping.meta.Setting

@ConfigSerializable
@JvmRecord
data class FabricServerTetherConfiguration(
    @Setting("rabbit_mq_client") val rabbitMQClient: RabbitMQClient.Config,
    val heartbeat: Heartbeat.Config,
    val cache: RedisCloudCache.Config,
    val vault: HikariCloudVault.Config,
)
