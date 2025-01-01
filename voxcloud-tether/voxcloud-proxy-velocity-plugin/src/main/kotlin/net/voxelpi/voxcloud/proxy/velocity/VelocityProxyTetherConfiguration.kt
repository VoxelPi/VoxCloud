package net.voxelpi.voxcloud.proxy.velocity

import net.voxelpi.voxcloud.cloud.link.RabbitMQClient
import org.spongepowered.configurate.objectmapping.ConfigSerializable
import org.spongepowered.configurate.objectmapping.meta.Setting

@ConfigSerializable
data class VelocityProxyTetherConfiguration(
    @Setting("rabbit_mq_client") val rabbitMQClient: RabbitMQClient.Config,
)
