package net.voxelpi.voxcloud.cloud.link

import com.rabbitmq.client.BuiltinExchangeType
import com.rabbitmq.client.Channel
import org.spongepowered.configurate.objectmapping.ConfigSerializable

abstract class Heartbeat(
    protected val client: RabbitMQClient,
    protected val config: Config,
) {

    protected var channel: Channel? = null

    protected fun setup(): Result<Unit> {
        try {
            val connection = client.connection ?: run {
                throw IllegalStateException("RabbitMQ client is not connected")
            }

            // Create a new channel.
            val channel = connection.createChannel()

            // Declare exchanges.
            channel.exchangeDeclare(CONTROLLER_HEARTBEAT_EXCHANGE_ID, BuiltinExchangeType.FANOUT)
            channel.exchangeDeclare(INSTANCE_HEARTBEAT_EXCHANGE_ID, BuiltinExchangeType.FANOUT)

            // Run setup logic.
            setupChannel(channel)

            // Update instance variables.
            this.channel = channel

            return Result.success(Unit)
        } catch (exception: Exception) {
            return Result.failure(Exception("Failed to connect to RabbitMQ server", exception))
        }
    }

    protected abstract fun setupChannel(channel: Channel)

    /**
     * The configuration of the heartbeat
     * @property interval The interval in seconds in which a heartbeat is sent.
     * @property timeout The max time in seconds between heartbeats.
     */
    @ConfigSerializable
    @JvmRecord
    data class Config(
        val interval: Long,
        val timeout: Long,
    )

    companion object {
        const val CONTROLLER_HEARTBEAT_EXCHANGE_ID = "controller_heartbeat"

        const val INSTANCE_HEARTBEAT_EXCHANGE_ID = "instance_heartbeat"
    }
}
