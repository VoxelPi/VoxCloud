package net.voxelpi.voxcloud.cloud.link

import com.google.gson.FieldNamingPolicy
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.JsonObject
import com.rabbitmq.client.BuiltinExchangeType
import com.rabbitmq.client.Channel
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.link.CloudLink
import net.voxelpi.voxcloud.cloud.api.link.protocol.LinkPacket
import net.voxelpi.voxcloud.cloud.api.link.protocol.controllerbound.ControllerBoundPacket
import net.voxelpi.voxcloud.cloud.api.link.protocol.proxybound.ProxyBoundPacket
import net.voxelpi.voxcloud.cloud.api.link.protocol.serverbound.ServerBoundPacket
import net.voxelpi.voxcloud.cloud.api.serialization.gson.registerVoxCloudNetworkTypeAdapters
import java.io.IOException
import kotlin.reflect.KType
import kotlin.reflect.javaType
import kotlin.reflect.typeOf

abstract class RabbitMQCloudLink(
    protected val client: RabbitMQClient,
) : CloudLink {

    protected var channel: Channel? = null

    private val typeAdapters: MutableMap<KType, Any> = mutableMapOf()

    private val gsonBuilderActions: MutableList<(builder: GsonBuilder) -> Unit> = mutableListOf(
        GsonBuilder::registerVoxCloudNetworkTypeAdapters,
    )

    protected var gson: Gson = createGsonInstance()

    @OptIn(ExperimentalStdlibApi::class)
    private fun createGsonInstance(): Gson {
        return GsonBuilder().apply {
            setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES)
            typeAdapters.forEach { type, adapter ->
                registerTypeAdapter(type.javaType, adapter)
            }
            gsonBuilderActions.forEach { it.invoke(this) }
        }.create()
    }

    fun registerTypeAdapter(type: KType, adapter: Any) {
        typeAdapters[type] = adapter
    }

    inline fun <reified T> registerTypeAdapter(adapter: Any) {
        registerTypeAdapter(typeOf<T>(), adapter)
    }

    fun registerGsonBuilderAction(action: (GsonBuilder) -> Unit) {
        gsonBuilderActions.add(action)
    }

    fun updateSerializer() {
        gson = createGsonInstance()
    }

    open fun start(): Result<Unit> {
        try {
            val connection = client.connection ?: run {
                throw IllegalStateException("RabbitMQ client is not connected")
            }

            // Create a new channel.
            val channel = connection.createChannel()

            // Declare exchanges.
            channel.exchangeDeclare(CONTROLLER_EXCHANGE_ID, BuiltinExchangeType.FANOUT)
            channel.exchangeDeclare(PROXY_EXCHANGE_ID, BuiltinExchangeType.FANOUT)
            channel.exchangeDeclare(SERVER_EXCHANGE_ID, BuiltinExchangeType.DIRECT)

            // Run setup logic.
            setupChannel(channel)

            // Update instance variables.
            this.channel = channel

            return Result.success(Unit)
        } catch (exception: Exception) {
            return Result.failure(Exception("Failed to start cloud link", exception))
        }
    }

    protected abstract fun setupChannel(channel: Channel)

    override fun sendPacketToCloud(packet: ControllerBoundPacket): Result<Unit> {
        // Create message.
        val fullPacket = JsonObject()
        fullPacket.addProperty("id", LinkPacket.packetIdentifier(packet::class).asString())
        fullPacket.add("data", gson.toJsonTree(packet))
        val message = gson.toJson(fullPacket).toByteArray(Charsets.UTF_8)

        // Send message.
        return sendMessageToCloud(message)
    }

    private fun sendMessageToCloud(data: ByteArray): Result<Unit> {
        if (channel == null) {
            return Result.failure(IllegalStateException("RabbitMQ client is not connected"))
        }
        try {
            channel!!.basicPublish(
                CONTROLLER_EXCHANGE_ID,
                "",
                null,
                data,
            )
            return Result.success(Unit)
        } catch (exception: Throwable) {
            return Result.failure(IOException("Failed to send packet to cloud", exception))
        }
    }

    override fun sendPacketToProxy(packet: ProxyBoundPacket): Result<Unit> {
        // Create message.
        val fullPacket = JsonObject()
        fullPacket.addProperty("id", LinkPacket.packetIdentifier(packet::class).asString())
        fullPacket.add("data", gson.toJsonTree(packet))
        val message = gson.toJson(fullPacket).toByteArray(Charsets.UTF_8)

        // Send message.
        return sendMessageToProxy(message)
    }

    private fun sendMessageToProxy(data: ByteArray): Result<Unit> {
        if (channel == null) {
            return Result.failure(IllegalStateException("RabbitMQ client is not connected"))
        }
        try {
            channel!!.basicPublish(
                PROXY_EXCHANGE_ID,
                "",
                null,
                data,
            )
            return Result.success(Unit)
        } catch (exception: Exception) {
            return Result.failure(Exception("Failed to send packet to proxy", exception))
        }
    }

    override fun sendPacketToServer(packet: ServerBoundPacket, server: CloudId): Result<Unit> {
        // Create message.
        val fullPacket = JsonObject()
        fullPacket.addProperty("id", LinkPacket.packetIdentifier(packet::class).asString())
        fullPacket.add("data", gson.toJsonTree(packet))
        val message = gson.toJson(fullPacket).toByteArray(Charsets.UTF_8)

        // Send message.
        return sendMessageToServer(message, server)
    }

    private fun sendMessageToServer(packet: ByteArray, server: CloudId): Result<Unit> {
        if (channel == null) {
            return Result.failure(IllegalStateException("RabbitMQ client is not connected"))
        }
        try {
            channel!!.basicPublish(
                SERVER_EXCHANGE_ID,
                server.uniqueId.toString(),
                null,
                packet,
            )
            return Result.success(Unit)
        } catch (exception: Exception) {
            return Result.failure(Exception("Failed to send packet to server $server", exception))
        }
    }

    open fun stop() {
        channel?.close()
        channel = null
    }

    companion object {
        const val CONTROLLER_EXCHANGE_ID = "controller"

        const val PROXY_EXCHANGE_ID = "proxy"

        const val SERVER_EXCHANGE_ID = "server"
    }
}
