package net.voxelpi.voxcloud.platform.proxy.velocity

import net.voxelpi.voxcloud.network.link.RabbitMQClient
import org.spongepowered.configurate.objectmapping.ConfigSerializable
import org.spongepowered.configurate.objectmapping.meta.Setting

@ConfigSerializable
data class VelocityVoxCloudConfiguration(
    @Setting("rabbit_mq_client") val rabbitMQClient: RabbitMQClient.Config,
)
