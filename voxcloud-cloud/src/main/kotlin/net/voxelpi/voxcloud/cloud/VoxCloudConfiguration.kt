package net.voxelpi.voxcloud.cloud

import net.voxelpi.voxcloud.network.link.RabbitMQClient
import org.spongepowered.configurate.objectmapping.ConfigSerializable
import org.spongepowered.configurate.objectmapping.meta.Setting

@ConfigSerializable
@JvmRecord
data class VoxCloudConfiguration(
    val port: Int,
    val serverPortsStart: Int,
    @Setting("rabbit_mq_client") val rabbitMQClient: RabbitMQClient.Config,
)
