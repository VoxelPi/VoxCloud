package net.voxelpi.voxcloud.controller

import net.voxelpi.voxcloud.cloud.link.RabbitMQClient
import org.spongepowered.configurate.objectmapping.ConfigSerializable
import org.spongepowered.configurate.objectmapping.meta.Setting

@ConfigSerializable
@JvmRecord
data class CloudControllerConfiguration(
    val port: Int,
    val serverPortsStart: Int,
    @Setting("rabbit_mq_client") val rabbitMQClient: RabbitMQClient.Config,
)
