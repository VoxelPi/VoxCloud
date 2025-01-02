package net.voxelpi.voxcloud.tether.link

import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.rabbitmq.client.Channel
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.link.Heartbeat
import net.voxelpi.voxcloud.cloud.link.RabbitMQClient
import org.slf4j.Logger
import java.io.IOException

abstract class InstanceHeartbeat(
    client: RabbitMQClient,
    config: Config,
    protected val instanceId: CloudId,
    protected val logger: Logger,
) : Heartbeat(client, config) {

    /**
     * Starts a periodic heartbeat.
     */
    abstract fun start()

    /**
     * Stops the periodic heartbeat.
     */
    abstract fun stop()

    private var lastHeartbeatTime: Long = System.currentTimeMillis()

    override fun setupChannel(channel: Channel) {
        // Declare a queue and bind it to the "cloud heartbeat" exchange.
        val queueName: String = channel.queueDeclare().queue
        channel.queueBind(queueName, CONTROLLER_HEARTBEAT_EXCHANGE_ID, "")

        // Listen to the created queue
        channel.basicConsume(
            queueName,
            true,
            "instance-${instanceId}-heartbeat-receiver",
            { consumerTag, message ->
                val packet = JsonParser.parseString(message.body.toString(Charsets.UTF_8)).asJsonObject
                val time = packet["time"].asLong
                handleCloudHeartbeat(time)
            },
            { consumerTag -> }
        )
    }

    /**
     * Sends a heartbeat to all connected instances.
     */
    fun sendInstanceHeartbeat(): Result<Unit> {
        if (channel == null) {
            return Result.failure(IllegalStateException("RabbitMQ client is not connected"))
        }

        // Create message.
        val packet = JsonObject()
        packet.addProperty("id", instanceId.qualifier)
        packet.addProperty("time", System.currentTimeMillis())
        val message = packet.toString().toByteArray(Charsets.UTF_8)

        // Send message.
        try {
            channel!!.basicPublish(INSTANCE_HEARTBEAT_EXCHANGE_ID, "", null, message)
            return Result.success(Unit)
        } catch (exception: Throwable) {
            return Result.failure(IOException("Failed to send heartbeat", exception))
        }
    }

    fun isAlive(): Boolean {
        return (System.currentTimeMillis() - lastHeartbeatTime) < (config.timeout * 1000)
    }

    fun isDead(): Boolean {
        return !isAlive()
    }

    private fun handleCloudHeartbeat(time: Long) {
        lastHeartbeatTime = time
    }
}
