package net.voxelpi.voxcloud.server.link

import com.google.gson.JsonParser
import com.rabbitmq.client.Channel
import net.kyori.adventure.key.Key
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.link.protocol.LinkPacket
import net.voxelpi.voxcloud.cloud.api.link.protocol.serverbound.ServerBoundPacket
import net.voxelpi.voxcloud.cloud.link.RabbitMQClient
import net.voxelpi.voxcloud.cloud.link.RabbitMQCloudLink
import net.voxelpi.voxcloud.cloud.link.protocol.serverbound.ServerBoundMessagePacket
import net.voxelpi.voxcloud.server.api.link.ServerCloudLink
import org.slf4j.Logger
import kotlin.reflect.KClass
import kotlin.reflect.full.createType
import kotlin.reflect.jvm.javaType

class RabbitMQServerCloudLink(
    nodeId: CloudId,
    client: RabbitMQClient,
    private val logger: Logger,
) : RabbitMQCloudLink(nodeId, client), ServerCloudLink {

    val packetHandlers: MutableMap<Key, (ServerBoundPacket, CloudId) -> Unit> = mutableMapOf()
    val packetTypes: MutableMap<Key, KClass<out ServerBoundPacket>> = mutableMapOf()

    init {
        registerHandler { packet: ServerBoundMessagePacket, sender: CloudId ->
            logger.info("[$sender] ${packet.message}")
        }
    }

    @Suppress("UNCHECKED_CAST")
    override fun <P : ServerBoundPacket> registerHandler(type: KClass<P>, handler: (P, CloudId) -> Unit) {
        val id = LinkPacket.packetIdentifier(type)
        packetHandlers[id] = handler as (ServerBoundPacket, CloudId) -> Unit
        packetTypes[id] = type
    }

    /**
     * Registers a handler for server-bound packets of the given type [P] that are send to this node.
     * The handler takes the packet and the id of the sending node.
     */
    inline fun <reified P : ServerBoundPacket> registerHandler(noinline handler: (P, CloudId) -> Unit) {
        registerHandler(P::class, handler)
    }

    override fun setupChannel(channel: Channel) {
        // Declare a queue and bind it to the "server" exchange.
        val queueName: String = channel.queueDeclare().queue
        channel.queueBind(queueName, SERVER_EXCHANGE_ID, nodeId.uniqueId.toString())
        channel.queueBind(queueName, SERVERS_EXCHANGE_ID, "")

        // Listen to the created queue
        channel.basicConsume(
            queueName,
            true,
            "server-${nodeId}-receiver",
            { consumerTag, message ->
                val packet = JsonParser.parseString(message.body.toString(Charsets.UTF_8)).asJsonObject
                val id = Key.key(packet["id"].asString)
                val sender = CloudId.fromQualifier(packet["sender"].asString)
                val packetType = packetTypes[id] ?: run {
                    logger.warn("Received packet with unknown id '$id'")
                    return@basicConsume
                }
                val data = runCatching { gson.fromJson<ServerBoundPacket>(packet["data"], packetType.createType().javaType) }.getOrElse {
                    logger.error("Failed to parse server packet '$id' with payload '${packet["data"]}'")
                    return@basicConsume
                }
                handlePacket(data, sender)
            },
            { consumerTag -> }
        )
    }

    override fun sendPacketToServer(packet: ServerBoundPacket, server: CloudId): Result<Unit> {
        // If the packet is sent to this server, handle the packet directly.
        if (nodeId.qualifier == server.qualifier) {
            handlePacket(packet, nodeId)
            return Result.success(Unit)
        }

        // Send packet via link.
        return super.sendPacketToServer(packet, server)
    }

    private fun handlePacket(packet: ServerBoundPacket, sender: CloudId) {
        val id = LinkPacket.packetIdentifier(packet::class)
        val handler = packetHandlers[id] ?: run {
            logger.warn("Received unhandled packet '$id'")
            return
        }
        try {
            handler.invoke(packet, sender)
        } catch (exception: Exception) {
            logger.error("Error while handling packed $id", exception)
        }
    }
}
