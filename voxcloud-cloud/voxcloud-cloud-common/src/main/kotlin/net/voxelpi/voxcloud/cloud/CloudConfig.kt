package net.voxelpi.voxcloud.cloud

import net.voxelpi.voxcloud.cloud.cache.RedisCloudCache
import net.voxelpi.voxcloud.cloud.link.Heartbeat
import net.voxelpi.voxcloud.cloud.link.RabbitMQClient
import net.voxelpi.voxcloud.cloud.vault.HikariCloudVault

interface CloudConfig {

    val rabbitMQClient: RabbitMQClient.Config

    val heartbeat: Heartbeat.Config

    val cache: RedisCloudCache.Config

    val vault: HikariCloudVault.Config
}
