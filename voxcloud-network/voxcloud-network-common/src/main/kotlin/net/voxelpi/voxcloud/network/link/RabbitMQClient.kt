package net.voxelpi.voxcloud.network.link

import com.rabbitmq.client.Connection
import com.rabbitmq.client.ConnectionFactory

class RabbitMQClient(
    val name: String,
    config: Config,
) {

    private val factory = ConnectionFactory().apply {
        host = config.host
        port = config.port
        username = config.username
        password = config.password
    }

    var connection: Connection? = null
        private set

    val isConnected: Boolean
        get() = connection != null

    fun connect(): Result<Unit> {
        try {
            // Connect to the RabbitMQ server.
            connection = factory.newConnection(name)

            return Result.success(Unit)
        } catch (exception: Throwable) {
            return Result.failure(Exception("Failed to connect to RabbitMQ server", exception))
        }
    }

    fun disconnect() {
        connection?.close()
        connection = null
    }

    @JvmRecord
    data class Config(
        val host: String = "localhost",
        val port: Int = 5672,
        val username: String = "username",
        val password: String = "password",
    )
}
