package net.voxelpi.voxcloud.platform.server.link

import com.google.gson.JsonParser
import com.rabbitmq.client.Channel
import net.kyori.adventure.key.Key
import net.voxelpi.voxcloud.network.api.link.protocol.LinkPacket
import net.voxelpi.voxcloud.network.api.link.protocol.LinkPacketReceiver
import net.voxelpi.voxcloud.network.api.link.protocol.serverbound.ServerBoundPacket
import net.voxelpi.voxcloud.network.api.service.NetworkServiceId
import net.voxelpi.voxcloud.network.link.RabbitMQClient
import net.voxelpi.voxcloud.network.link.RabbitMQNetworkLink
import org.slf4j.Logger
import kotlin.reflect.KClass
import kotlin.reflect.full.createType
import kotlin.reflect.javaType

class RabbitMQServerLink(
    client: RabbitMQClient,
    private val serverId: NetworkServiceId,
    private val logger: Logger,
) : RabbitMQNetworkLink(client), LinkPacketReceiver<ServerBoundPacket> {

    private var queueName: String? = null

    val packetHandlers: MutableMap<Key, (ServerBoundPacket) -> Unit> = mutableMapOf()
    val packetTypes: MutableMap<Key, KClass<out ServerBoundPacket>> = mutableMapOf()

    @Suppress("UNCHECKED_CAST")
    override fun <P : ServerBoundPacket> registerHandler(type: KClass<P>, handler: (P) -> Unit) {
        val id = LinkPacket.packetIdentifier(type)
        packetHandlers[id] = handler as (ServerBoundPacket) -> Unit
        packetTypes[id] = type
    }

    inline fun <reified P : ServerBoundPacket> registerHandler(noinline handler: (P) -> Unit) {
        registerHandler(P::class, handler)
    }

    @OptIn(ExperimentalStdlibApi::class)
    override fun setupChannel(channel: Channel) {
        // Declare a queue and bind it to the "server" exchange.
        val queueName: String = channel.queueDeclare().queue
        channel.queueBind(queueName, SERVER_EXCHANGE_ID, serverId.uniqueId.toString())

        // Listen to the created queue
        channel.basicConsume(
            queueName,
            true,
            "server-${serverId}-receiver",
            { consumerTag, message ->
                val packet = JsonParser.parseString(message.body.toString(Charsets.UTF_8)).asJsonObject
                val id = Key.key(packet["id"].asString)
                val packetType = packetTypes[id] ?: run {
                    logger.warn("Received packet with unknown id '$id'")
                    return@basicConsume
                }
                val data = gson.fromJson<ServerBoundPacket>(packet["data"], packetType.createType().javaType)
                val handler = packetHandlers[id]!!
                handler.invoke(data)
            },
            { consumerTag -> }
        )

        this.queueName = queueName
    }

    override fun stop() {
        super.stop()
        this.queueName = null
    }
}
