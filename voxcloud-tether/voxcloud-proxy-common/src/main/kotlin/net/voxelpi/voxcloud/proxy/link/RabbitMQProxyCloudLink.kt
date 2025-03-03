package net.voxelpi.voxcloud.proxy.link

import com.google.gson.JsonParser
import com.rabbitmq.client.Channel
import net.kyori.adventure.key.Key
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.link.protocol.LinkPacket
import net.voxelpi.voxcloud.cloud.api.link.protocol.proxybound.ProxyBoundPacket
import net.voxelpi.voxcloud.cloud.link.RabbitMQClient
import net.voxelpi.voxcloud.cloud.link.RabbitMQCloudLink
import net.voxelpi.voxcloud.cloud.link.protocol.proxybound.ProxyBoundMessagePacket
import net.voxelpi.voxcloud.proxy.api.link.ProxyCloudLink
import org.slf4j.Logger
import kotlin.reflect.KClass
import kotlin.reflect.full.createType
import kotlin.reflect.jvm.javaType

class RabbitMQProxyCloudLink(
    nodeId: CloudId,
    client: RabbitMQClient,
    private val logger: Logger,
) : RabbitMQCloudLink(nodeId, client), ProxyCloudLink {

    val packetHandlers: MutableMap<Key, (ProxyBoundPacket, CloudId) -> Unit> = mutableMapOf()
    val packetTypes: MutableMap<Key, KClass<out ProxyBoundPacket>> = mutableMapOf()

    init {
        registerHandler { packet: ProxyBoundMessagePacket, sender: CloudId ->
            logger.info("[$sender] ${packet.message}")
        }
    }

    @Suppress("UNCHECKED_CAST")
    override fun <P : ProxyBoundPacket> registerHandler(type: KClass<P>, handler: (P, CloudId) -> Unit) {
        val id = LinkPacket.packetIdentifier(type)
        packetHandlers[id] = handler as (ProxyBoundPacket, CloudId) -> Unit
        packetTypes[id] = type
    }

    /**
     * Registers a handler for proxy-bound packets of the given type [P] that are send to this node.
     * The handler takes the packet and the id of the sending node.
     */
    inline fun <reified P : ProxyBoundPacket> registerHandler(noinline handler: (P, CloudId) -> Unit) {
        registerHandler(P::class, handler)
    }

    override fun setupChannel(channel: Channel) {
        // Declare a queue and bind it to the "proxy" exchange.
        val queueName = channel.queueDeclare().queue
        channel.queueBind(queueName, PROXY_EXCHANGE_ID, "")

        // Listen to the created queue
        channel.basicConsume(
            queueName,
            true,
            "proxy-receiver",
            { consumerTag, message ->
                val packet = JsonParser.parseString(message.body.toString(Charsets.UTF_8)).asJsonObject
                val id = Key.key(packet["id"].asString)
                val sender = CloudId.fromQualifier(packet["sender"].asString)
                val packetType = packetTypes[id] ?: run {
                    logger.warn("Received packet with unknown id '$id'")
                    return@basicConsume
                }
                val data = runCatching { gson.fromJson<ProxyBoundPacket>(packet["data"], packetType.createType().javaType) }.getOrElse {
                    logger.error("Failed to parse proxy packet '$id' with payload '${packet["data"]}'")
                    return@basicConsume
                }
                handlePacket(data, sender)
            },
            { consumerTag -> }
        )
    }

    override fun sendPacketToProxy(packet: ProxyBoundPacket): Result<Unit> {
        handlePacket(packet, nodeId)
        return Result.success(Unit)
    }

    private fun handlePacket(packet: ProxyBoundPacket, sender: CloudId) {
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
