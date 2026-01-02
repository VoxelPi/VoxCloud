package net.voxelpi.voxcloud.cloud.link

import com.google.gson.FieldNamingPolicy
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.rabbitmq.client.BuiltinExchangeType
import com.rabbitmq.client.Channel
import net.kyori.adventure.key.Key
import net.voxelpi.mclib.api.serialization.gson.mcLibSerializers
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.link.CloudLink
import net.voxelpi.voxcloud.cloud.api.link.protocol.LinkPacket
import net.voxelpi.voxcloud.cloud.api.link.protocol.cloudbound.CloudBoundPacket
import net.voxelpi.voxcloud.cloud.api.link.protocol.controllerbound.ControllerBoundPacket
import net.voxelpi.voxcloud.cloud.api.link.protocol.proxybound.ProxyBoundPacket
import net.voxelpi.voxcloud.cloud.api.link.protocol.serverbound.ServerBoundPacket
import net.voxelpi.voxcloud.cloud.api.serialization.gson.registerVoxCloudTypeAdapters
import net.voxelpi.voxcloud.cloud.link.protocol.cloudbound.CloudBoundMessagePacket
import net.voxelpi.voxcloud.cloud.link.protocol.controllerbound.ControllerBoundMessagePacket
import net.voxelpi.voxcloud.cloud.link.protocol.proxybound.ProxyBoundMessagePacket
import net.voxelpi.voxcloud.cloud.link.protocol.serverbound.ServerBoundMessagePacket
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import java.io.IOException
import kotlin.reflect.KClass
import kotlin.reflect.KType
import kotlin.reflect.full.createType
import kotlin.reflect.jvm.javaType
import kotlin.reflect.typeOf

abstract class RabbitMQCloudLink(
    protected val nodeId: CloudId,
    protected val client: RabbitMQClient,
) : CloudLink {

    protected var channel: Channel? = null

    private val typeAdapters: MutableMap<KType, Any> = mutableMapOf()

    private val gsonBuilderActions: MutableList<(builder: GsonBuilder) -> Unit> = mutableListOf(
        GsonBuilder::registerVoxCloudTypeAdapters,
    )

    protected var gson: Gson = createGsonInstance()

    private val cloudBoundPacketHandlers: MutableMap<Key, (CloudBoundPacket, CloudId) -> Unit> = mutableMapOf()
    private val cloudBoundPacketTypes: MutableMap<Key, KClass<out CloudBoundPacket>> = mutableMapOf()

    init {
        registerCloudHandler { packet: CloudBoundMessagePacket, sender: CloudId ->
            logger.info("[$sender] ${packet.message}")
        }
    }

    private fun createGsonInstance(): Gson {
        return GsonBuilder().apply {
            setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES)
            mcLibSerializers()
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
            channel.exchangeDeclare(CLOUD_EXCHANGE_ID, BuiltinExchangeType.FANOUT)
            channel.exchangeDeclare(CONTROLLER_EXCHANGE_ID, BuiltinExchangeType.FANOUT)
            channel.exchangeDeclare(PROXY_EXCHANGE_ID, BuiltinExchangeType.FANOUT)
            channel.exchangeDeclare(SERVER_EXCHANGE_ID, BuiltinExchangeType.DIRECT)
            channel.exchangeDeclare(SERVERS_EXCHANGE_ID, BuiltinExchangeType.FANOUT)

            // Declare a queue and bind it to the "cloud" exchange.
            val queueName = channel.queueDeclare().queue
            channel.queueBind(queueName, CLOUD_EXCHANGE_ID, "")

            // Listen to the created queue
            channel.basicConsume(
                queueName,
                true,
                "cloud-receiver",
                { consumerTag, message ->
                    val packet = JsonParser.parseString(message.body.toString(Charsets.UTF_8)).asJsonObject
                    val id = Key.key(packet["id"].asString)
                    val sender = CloudId.fromQualifier(packet["sender"].asString)
                    if (sender == nodeId) {
                        // Skip own packets.
                        return@basicConsume
                    }

                    val packetType = cloudBoundPacketTypes[id] ?: run {
                        logger.warn("Received packet with unknown id '$id'")
                        return@basicConsume
                    }
                    val data = runCatching { gson.fromJson<CloudBoundPacket>(packet["data"], packetType.createType().javaType) }.getOrElse {
                        logger.error("Failed to parse cloud packet '$id' with payload '${packet["data"]}'")
                        return@basicConsume
                    }
                    handleCloudBoundPacket(data, sender)
                },
                { consumerTag -> }
            )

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

    override fun sendPacketToCloud(packet: CloudBoundPacket, sendToSelf: Boolean): Result<Unit> {
        if (sendToSelf) {
            handleCloudBoundPacket(packet, nodeId)
        }
        return sendMessageToCloud(buildMessage(packet))
    }

    /**
     * Sends a message to all nodes in the cloud, excluding this node.
     */
    private fun sendMessageToCloud(data: ByteArray): Result<Unit> {
        if (channel == null) {
            return Result.failure(IllegalStateException("RabbitMQ client is not connected"))
        }
        try {
            channel!!.basicPublish(
                CLOUD_EXCHANGE_ID,
                "",
                null,
                data,
            )
            return Result.success(Unit)
        } catch (exception: Throwable) {
            return Result.failure(IOException("Failed to send packet to cloud", exception))
        }
    }

    override fun sendMessageToCloud(message: String, sendToSelf: Boolean) {
        sendPacketToCloud(CloudBoundMessagePacket(message), sendToSelf).getOrThrow()
    }

    override fun sendPacketToController(packet: ControllerBoundPacket): Result<Unit> {
        return sendMessageToController(buildMessage(packet))
    }

    private fun sendMessageToController(data: ByteArray): Result<Unit> {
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
            return Result.failure(IOException("Failed to send packet to controller", exception))
        }
    }

    override fun sendMessageToController(message: String) {
        sendPacketToController(ControllerBoundMessagePacket(message)).getOrThrow()
    }

    override fun sendPacketToProxy(packet: ProxyBoundPacket): Result<Unit> {
        return sendMessageToProxy(buildMessage(packet))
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

    override fun sendMessageToProxy(message: String) {
        sendPacketToProxy(ProxyBoundMessagePacket(message)).getOrThrow()
    }

    override fun sendPacketToServer(packet: ServerBoundPacket, server: CloudId): Result<Unit> {
        return sendMessageToServer(buildMessage(packet), server)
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

    override fun sendMessageToServer(message: String, server: CloudId) {
        sendPacketToServer(ServerBoundMessagePacket(message), server).getOrThrow()
    }

    override fun sendMessageToServers(message: String) {
        sendPacketToServers(ServerBoundMessagePacket(message)).getOrThrow()
    }

    override fun sendPacketToServers(packet: ServerBoundPacket): Result<Unit> {
        return sendMessageToServers(buildMessage(packet))
    }

    private fun sendMessageToServers(packet: ByteArray): Result<Unit> {
        if (channel == null) {
            return Result.failure(IllegalStateException("RabbitMQ client is not connected"))
        }
        try {
            channel!!.basicPublish(
                SERVERS_EXCHANGE_ID,
                "",
                null,
                packet,
            )
            return Result.success(Unit)
        } catch (exception: Exception) {
            return Result.failure(Exception("Failed to send packet to all servers", exception))
        }
    }

    private fun buildMessage(packet: LinkPacket): ByteArray {
        val json = JsonObject()
        json.addProperty("id", LinkPacket.packetIdentifier(packet::class).asString())
        json.addProperty("sender", nodeId.qualifier)
        json.add("data", gson.toJsonTree(packet))
        return gson.toJson(json).toByteArray(Charsets.UTF_8)
    }

    open fun stop() {
        channel?.close()
        channel = null
    }

    @Suppress("UNCHECKED_CAST")
    override fun <P : CloudBoundPacket> registerCloudHandler(type: KClass<P>, handler: (packet: P, sender: CloudId) -> Unit) {
        val id = LinkPacket.packetIdentifier(type)
        cloudBoundPacketHandlers[id] = handler as (CloudBoundPacket, CloudId) -> Unit
        cloudBoundPacketTypes[id] = type
    }

    inline fun <reified P : CloudBoundPacket> registerCloudHandler(noinline handler: (packet: P, sender: CloudId) -> Unit) {
        registerCloudHandler(P::class, handler)
    }

    private fun handleCloudBoundPacket(packet: CloudBoundPacket, sender: CloudId) {
        val id = LinkPacket.packetIdentifier(packet::class)
        val handler = cloudBoundPacketHandlers[id] ?: run {
            logger.warn("Received unhandled packet '$id'")
            return
        }
        try {
            handler.invoke(packet, sender)
        } catch (exception: Exception) {
            logger.error("Error while handling packed $id", exception)
        }
    }

    companion object {
        const val CLOUD_EXCHANGE_ID: String = "cloud"

        const val CONTROLLER_EXCHANGE_ID = "controller"

        const val PROXY_EXCHANGE_ID = "proxy"

        const val SERVER_EXCHANGE_ID = "server"

        const val SERVERS_EXCHANGE_ID = "servers"

        private val logger: Logger = LoggerFactory.getLogger(this::class.java)
    }
}
