package net.voxelpi.voxcloud.cloud.link

import com.rabbitmq.client.Channel
import io.github.oshai.kotlinlogging.KotlinLogging
import net.voxelpi.voxcloud.network.link.RabbitMQClient
import net.voxelpi.voxcloud.network.link.RabbitMQLinkConstants

class RabbitMQCloudLinkReceiver(
    private val client: RabbitMQClient,
) {

    private var channel: Channel? = null

    fun start(): Result<Unit> {
        try {
            val connection = client.connection ?: run {
                throw IllegalStateException("RabbitMQ client is not connected")
            }

            // Create a new channel.
            val channel = connection.createChannel()

            // Declare the "cloud" exchange.
            channel.exchangeDeclare(RabbitMQLinkConstants.CLOUD_EXCHANGE_ID, "fanout")

            // Declare a queue and bind it to the "cloud" exchange.
            channel.queueDeclare(CLOUD_INBOX_QUEUE_ID, false, true, true, null)
            channel.queueBind(CLOUD_INBOX_QUEUE_ID, RabbitMQLinkConstants.CLOUD_EXCHANGE_ID, "")

            // Listen to
            channel.basicConsume(
                CLOUD_INBOX_QUEUE_ID,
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

            return Result.success(Unit)
        } catch (exception: Exception) {
            return Result.failure(Exception("Failed to connect to RabbitMQ server", exception))
        }
    }

    fun stop() {
        channel?.close()
        channel = null
    }

    companion object {
        private val logger = KotlinLogging.logger {}

        private const val CLOUD_INBOX_QUEUE_ID = "cloud_inbox"
    }
}
