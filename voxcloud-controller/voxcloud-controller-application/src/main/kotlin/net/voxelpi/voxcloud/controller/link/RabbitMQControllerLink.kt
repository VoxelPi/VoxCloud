package net.voxelpi.voxcloud.controller.link

import com.google.gson.JsonParser
import com.rabbitmq.client.Channel
import io.github.oshai.kotlinlogging.KotlinLogging
import net.kyori.adventure.key.Key
import net.voxelpi.voxcloud.cloud.api.link.protocol.LinkPacket
import net.voxelpi.voxcloud.cloud.api.link.protocol.LinkPacketReceiver
import net.voxelpi.voxcloud.cloud.api.link.protocol.cloudbound.CloudBoundPacket
import net.voxelpi.voxcloud.cloud.link.RabbitMQClient
import net.voxelpi.voxcloud.cloud.link.RabbitMQCloudLink
import kotlin.reflect.KClass
import kotlin.reflect.full.createType
import kotlin.reflect.javaType

class RabbitMQControllerLink(
    client: RabbitMQClient,
) : RabbitMQCloudLink(client), LinkPacketReceiver<CloudBoundPacket> {

    val packetHandlers: MutableMap<Key, (CloudBoundPacket) -> Unit> = mutableMapOf()
    val packetTypes: MutableMap<Key, KClass<out CloudBoundPacket>> = mutableMapOf()

    @Suppress("UNCHECKED_CAST")
    override fun <P : CloudBoundPacket> registerHandler(type: KClass<P>, handler: (P) -> Unit) {
        val id = LinkPacket.packetIdentifier(type)
        packetHandlers[id] = handler as (CloudBoundPacket) -> Unit
        packetTypes[id] = type
    }

    inline fun <reified P : CloudBoundPacket> registerHandler(noinline handler: (P) -> Unit) {
        registerHandler(P::class, handler)
    }

    @OptIn(ExperimentalStdlibApi::class)
    override fun setupChannel(channel: Channel) {
        // Declare a queue and bind it to the "cloud" exchange.
        channel.queueDeclare(CLOUD_INBOX_QUEUE_ID, false, true, true, null)
        channel.queueBind(CLOUD_INBOX_QUEUE_ID, CLOUD_EXCHANGE_ID, "")

        // Listen to the created queue
        channel.basicConsume(
            CLOUD_INBOX_QUEUE_ID,
            true,
            "controller-receiver",
            { consumerTag, message ->
                val packet = JsonParser.parseString(message.body.toString(Charsets.UTF_8)).asJsonObject
                val id = Key.key(packet["id"].asString)
                val packetType = packetTypes[id] ?: run {
                    logger.warn { "Received packet with unknown id '$id'" }
                    return@basicConsume
                }
                val data = gson.fromJson<CloudBoundPacket>(packet["data"], packetType.createType().javaType)
                handlePacket(data)
            },
            { consumerTag -> }
        )
    }

    override fun sendPacketToCloud(packet: CloudBoundPacket): Result<Unit> {
        handlePacket(packet)
        return Result.success(Unit)
    }

    private fun handlePacket(packet: CloudBoundPacket) {
        val id = LinkPacket.packetIdentifier(packet::class)
        val handler = packetHandlers[id] ?: run {
            logger.warn { "Received unhandled packet '$id'" }
            return
        }
        try {
            handler.invoke(packet)
        } catch (exception: Exception) {
            logger.error(exception) { "Error while handling packed $id" }
        }
    }

    companion object {
        private val logger = KotlinLogging.logger {}

        private const val CLOUD_INBOX_QUEUE_ID = "cloud_inbox"
    }
}
