package net.voxelpi.voxcloud.controller

import net.voxelpi.voxcloud.cloud.CloudConfig
import net.voxelpi.voxcloud.cloud.api.util.ResourcePackService
import net.voxelpi.voxcloud.cloud.cache.RedisCloudCache
import net.voxelpi.voxcloud.cloud.config.ProxyConfig
import net.voxelpi.voxcloud.cloud.link.Heartbeat
import net.voxelpi.voxcloud.cloud.link.RabbitMQClient
import net.voxelpi.voxcloud.cloud.vault.HikariCloudVault
import net.voxelpi.voxcloud.controller.instance.server.ServerPortAllocator
import org.spongepowered.configurate.objectmapping.ConfigSerializable
import org.spongepowered.configurate.objectmapping.meta.Setting

@ConfigSerializable
@JvmRecord
data class ControllerConfig(
    val port: Int,
    val serverPorts: List<ServerPortAllocator.PortRange>,
    @Setting("rabbit_mq_client") override val rabbitMQClient: RabbitMQClient.Config,
    override val heartbeat: Heartbeat.Config,
    override val cache: RedisCloudCache.Config,
    override val vault: HikariCloudVault.Config,
    val joinQueues: ProxyConfig.JoinQueues,
    val pingResponse: ProxyConfig.PingResponse,
    val tabList: ProxyConfig.TabList,
    val resourcePack: ResourcePackService.ResourcePackSource,
) : CloudConfig
