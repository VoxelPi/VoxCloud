package net.voxelpi.voxcloud.platform.server.paper

import net.voxelpi.voxcloud.network.link.RabbitMQClient
import org.spongepowered.configurate.objectmapping.ConfigSerializable
import org.spongepowered.configurate.objectmapping.meta.Setting

@ConfigSerializable
@JvmRecord
data class PaperVoxCloudConfiguration(
    @Setting("rabbit_mq_client") val rabbitMQClient: RabbitMQClient.Config,
)
