package net.voxelpi.voxcloud.network.link

import com.rabbitmq.client.BuiltinExchangeType
import com.rabbitmq.client.Channel
import net.voxelpi.voxcloud.network.api.link.LinkService
import net.voxelpi.voxcloud.network.api.service.NetworkServiceId

class RabbitMQLinkService(
    private val client: RabbitMQClient,
) : LinkService {

    private var channel: Channel? = null

    fun start(): Result<Unit> {
        try {
            val connection = client.connection ?: run {
                throw IllegalStateException("RabbitMQ client is not connected")
            }

            // Create a new channel.
            val channel = connection.createChannel()

            // Declare exchanges
            channel.exchangeDeclare(RabbitMQLinkConstants.CLOUD_EXCHANGE_ID, BuiltinExchangeType.FANOUT)
            channel.exchangeDeclare(RabbitMQLinkConstants.PROXY_EXCHANGE_ID, BuiltinExchangeType.FANOUT)
            channel.exchangeDeclare(RabbitMQLinkConstants.SERVER_EXCHANGE_ID, BuiltinExchangeType.DIRECT)

            // Update instance variables.
            this.channel = channel

            return Result.success(Unit)
        } catch (exception: Exception) {
            return Result.failure(Exception("Failed to connect to RabbitMQ server", exception))
        }
    }

    override suspend fun sendPacketToCloud(packet: ByteArray): Result<Unit> {
        check(channel != null) { "RabbitMQ client is not connected" }
        try {
            channel!!.basicPublish(
                RabbitMQLinkConstants.CLOUD_EXCHANGE_ID,
                "",
                null,
                packet,
            )
            return Result.success(Unit)
        } catch (exception: Exception) {
            return Result.failure(Exception("Failed to send packet to cloud", exception))
        }
    }

    override suspend fun sendPacketToProxy(packet: ByteArray): Result<Unit> {
        check(channel != null) { "RabbitMQ client is not connected" }
        try {
            channel!!.basicPublish(
                RabbitMQLinkConstants.PROXY_EXCHANGE_ID,
                "",
                null,
                packet,
            )
            return Result.success(Unit)
        } catch (exception: Exception) {
            return Result.failure(Exception("Failed to send packet to proxy", exception))
        }
    }

    override suspend fun sendPacketToServer(id: NetworkServiceId, packet: ByteArray): Result<Unit> {
        check(channel != null) { "RabbitMQ client is not connected" }
        try {
            channel!!.basicPublish(
                RabbitMQLinkConstants.SERVER_EXCHANGE_ID,
                id.uniqueId.toString(),
                null,
                packet,
            )
            return Result.success(Unit)
        } catch (exception: Exception) {
            return Result.failure(Exception("Failed to send packet to server $id", exception))
        }
    }

    fun stop() {
        channel?.close()
        channel = null
    }
}
