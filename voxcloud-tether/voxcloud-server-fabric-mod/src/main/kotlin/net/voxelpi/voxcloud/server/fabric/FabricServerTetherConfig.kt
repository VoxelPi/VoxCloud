package net.voxelpi.voxcloud.server.fabric

import net.voxelpi.voxcloud.cloud.cache.RedisCloudCache
import net.voxelpi.voxcloud.cloud.link.Heartbeat
import net.voxelpi.voxcloud.cloud.link.RabbitMQClient
import net.voxelpi.voxcloud.cloud.vault.HikariCloudVault
import net.voxelpi.voxcloud.server.ServerTetherConfig
import org.spongepowered.configurate.objectmapping.ConfigSerializable
import org.spongepowered.configurate.objectmapping.meta.Setting

@ConfigSerializable
@JvmRecord
data class FabricServerTetherConfig(
    @Setting("rabbit_mq_client") override val rabbitMQClient: RabbitMQClient.Config,
    override val heartbeat: Heartbeat.Config,
    override val cache: RedisCloudCache.Config,
    override val vault: HikariCloudVault.Config,
) : ServerTetherConfig
