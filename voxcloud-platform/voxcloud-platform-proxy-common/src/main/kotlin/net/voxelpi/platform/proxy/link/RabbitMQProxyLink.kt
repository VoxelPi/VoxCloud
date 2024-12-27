package net.voxelpi.platform.proxy.link

import com.google.gson.JsonParser
import com.rabbitmq.client.Channel
import net.kyori.adventure.key.Key
import net.voxelpi.voxcloud.network.api.link.protocol.LinkPacket
import net.voxelpi.voxcloud.network.api.link.protocol.LinkPacketReceiver
import net.voxelpi.voxcloud.network.api.link.protocol.proxybound.ProxyBoundPacket
import net.voxelpi.voxcloud.network.link.RabbitMQClient
import net.voxelpi.voxcloud.network.link.RabbitMQNetworkLink
import org.slf4j.Logger
import kotlin.reflect.KClass
import kotlin.reflect.full.createType
import kotlin.reflect.javaType

class RabbitMQProxyLink(
    client: RabbitMQClient,
    private val logger: Logger,
) : RabbitMQNetworkLink(client), LinkPacketReceiver<ProxyBoundPacket> {

    val packetHandlers: MutableMap<Key, (ProxyBoundPacket) -> Unit> = mutableMapOf()
    val packetTypes: MutableMap<Key, KClass<out ProxyBoundPacket>> = mutableMapOf()

    @Suppress("UNCHECKED_CAST")
    override fun <P : ProxyBoundPacket> registerHandler(type: KClass<P>, handler: (P) -> Unit) {
        val id = LinkPacket.packetIdentifier(type)
        packetHandlers[id] = handler as (ProxyBoundPacket) -> Unit
        packetTypes[id] = type
    }

    inline fun <reified P : ProxyBoundPacket> registerHandler(noinline handler: (P) -> Unit) {
        registerHandler(P::class, handler)
    }

    @OptIn(ExperimentalStdlibApi::class)
    override fun setupChannel(channel: Channel) {
        // Declare a queue and bind it to the "proxy" exchange.
        channel.queueDeclare(PROXY_INBOX_QUEUE_ID, false, true, true, null)
        channel.queueBind(PROXY_INBOX_QUEUE_ID, PROXY_EXCHANGE_ID, "")

        // Listen to the created queue
        channel.basicConsume(
            PROXY_INBOX_QUEUE_ID,
            true,
            "proxy-receiver",
            { consumerTag, message ->
                val packet = JsonParser.parseString(message.body.toString(Charsets.UTF_8)).asJsonObject
                val id = Key.key(packet["id"].asString)
                val packetType = packetTypes[id] ?: run {
                    logger.warn("Received packet with unknown id '$id'")
                    return@basicConsume
                }
                val data = gson.fromJson<ProxyBoundPacket>(packet["data"], packetType.createType().javaType)
                handlePacket(data)
            },
            { consumerTag -> }
        )
    }

    override fun sendPacketToProxy(packet: ProxyBoundPacket): Result<Unit> {
        handlePacket(packet)
        return Result.success(Unit)
    }

    private fun handlePacket(packet: ProxyBoundPacket) {
        val id = LinkPacket.packetIdentifier(packet::class)
        val handler = packetHandlers[id] ?: run {
            logger.warn("Received unhandled packet '$id'")
            return
        }
        try {
            handler.invoke(packet)
        } catch (exception: Exception) {
            logger.error("Error while handling packed $id", exception)
        }
    }

    companion object {
        private const val PROXY_INBOX_QUEUE_ID = "proxy_inbox"
    }
}
