package net.voxelpi.voxcloud.controller

import net.voxelpi.voxcloud.cloud.cache.RedisCloudCache
import net.voxelpi.voxcloud.cloud.link.Heartbeat
import net.voxelpi.voxcloud.cloud.link.RabbitMQClient
import net.voxelpi.voxcloud.cloud.vault.HikariCloudVault
import net.voxelpi.voxcloud.controller.instance.server.ServerPortAllocator
import org.spongepowered.configurate.objectmapping.ConfigSerializable
import org.spongepowered.configurate.objectmapping.meta.Setting

@ConfigSerializable
@JvmRecord
data class CloudControllerConfiguration(
    val port: Int,
    val serverPorts: List<ServerPortAllocator.PortRange>,
    @Setting("rabbit_mq_client") val rabbitMQClient: RabbitMQClient.Config,
    val heartbeat: Heartbeat.Config,
    val cache: RedisCloudCache.Config,
    val vault: HikariCloudVault.Config,
)
