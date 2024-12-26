package net.voxelpi.voxcloud.cloud.link

import com.rabbitmq.client.Channel
import io.github.oshai.kotlinlogging.KotlinLogging
import net.voxelpi.voxcloud.network.link.RabbitMQClient
import net.voxelpi.voxcloud.network.link.RabbitMQLinkConstants

class RabbitMQCloudLinkReceiver(
    private val client: RabbitMQClient,
) {

    private var channel: Channel? = null

    private var queueName: String? = null

    fun start(): Result<Unit> {
        try {
            val connection = client.connection ?: run {
                throw IllegalStateException("RabbitMQ client is not connected")
            }

            // Create a new channel.
            val channel = connection.createChannel()

            // Declare the "cloud" exchange.
            channel.exchangeDeclare(RabbitMQLinkConstants.CLOUD_EXCHANGE_ID, "fanout")

            // Declare an unnamed queue and bind it to the "cloud" exchange.
            val queueName = channel.queueDeclare().queue
            channel.queueBind(queueName, RabbitMQLinkConstants.CLOUD_EXCHANGE_ID, "")

            channel.basicConsume(
                queueName,
                true,
                "cloud-receiver",
                { consumerTag, message ->
                    logger.info { "Received message in $consumerTag: ${message.body.toString(Charsets.UTF_8)}" }
                },
                { consumerTag ->
                    logger.info { "Canceled message in $consumerTag" }
                }
            )

            // Update instance variables.
            this.channel = channel
            this.queueName = queueName

            return Result.success(Unit)
        } catch (exception: Exception) {
            return Result.failure(Exception("Failed to connect to RabbitMQ server", exception))
        }
    }

    fun stop() {
        channel?.close()
        queueName = null
        channel = null
    }

    companion object {
        private val logger = KotlinLogging.logger {}
    }
}
