package net.voxelpi.voxcloud.controller.link

import com.google.gson.JsonParser
import com.rabbitmq.client.Channel
import io.github.oshai.kotlinlogging.KotlinLogging
import net.kyori.adventure.key.Key
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.link.protocol.LinkPacket
import net.voxelpi.voxcloud.cloud.api.link.protocol.controllerbound.ControllerBoundPacket
import net.voxelpi.voxcloud.cloud.link.RabbitMQClient
import net.voxelpi.voxcloud.cloud.link.RabbitMQCloudLink
import net.voxelpi.voxcloud.cloud.link.protocol.controllerbound.ControllerBoundMessagePacket
import net.voxelpi.voxcloud.controller.api.link.ControllerCloudLink
import kotlin.reflect.KClass
import kotlin.reflect.full.createType
import kotlin.reflect.jvm.javaType

class RabbitMQControllerCloudLink(
    nodeId: CloudId,
    client: RabbitMQClient,
) : RabbitMQCloudLink(nodeId, client), ControllerCloudLink {

    val packetHandlers: MutableMap<Key, (ControllerBoundPacket, CloudId) -> Unit> = mutableMapOf()
    val packetTypes: MutableMap<Key, KClass<out ControllerBoundPacket>> = mutableMapOf()

    init {
        registerHandler { packet: ControllerBoundMessagePacket, sender: CloudId ->
            logger.info { "[$sender] ${packet.message}" }
        }
    }

    @Suppress("UNCHECKED_CAST")
    override fun <P : ControllerBoundPacket> registerHandler(type: KClass<P>, handler: (P, CloudId) -> Unit) {
        val id = LinkPacket.packetIdentifier(type)
        packetHandlers[id] = handler as (ControllerBoundPacket, CloudId) -> Unit
        packetTypes[id] = type
    }

    /**
     * Registers a handler for controller-bound packets of the given type [P] that are send to this node.
     * The handler takes the packet and the id of the sending node.
     */
    inline fun <reified P : ControllerBoundPacket> registerHandler(noinline handler: (P, CloudId) -> Unit) {
        registerHandler(P::class, handler)
    }

    override fun setupChannel(channel: Channel) {
        // Declare a queue and bind it to the "controller" exchange.
        val queueName = channel.queueDeclare().queue
        channel.queueBind(queueName, CONTROLLER_EXCHANGE_ID, "")

        // Listen to the created queue
        channel.basicConsume(
            queueName,
            true,
            "controller-receiver",
            { consumerTag, message ->
                val packet = JsonParser.parseString(message.body.toString(Charsets.UTF_8)).asJsonObject
                val id = Key.key(packet["id"].asString)
                val sender = CloudId.fromQualifier(packet["sender"].asString)
                val packetType = packetTypes[id] ?: run {
                    logger.warn { "Received packet with unknown id '$id'" }
                    return@basicConsume
                }
                val data = runCatching { gson.fromJson<ControllerBoundPacket>(packet["data"], packetType.createType().javaType) }.getOrElse {
                    logger.error { "Failed to parse controller packet '$id' with payload '${packet["data"]}'" }
                    return@basicConsume
                }
                handlePacket(data, sender)
            },
            { consumerTag -> }
        )
    }

    override fun sendPacketToController(packet: ControllerBoundPacket): Result<Unit> {
        handlePacket(packet, nodeId)
        return Result.success(Unit)
    }

    private fun handlePacket(packet: ControllerBoundPacket, sender: CloudId) {
        val id = LinkPacket.packetIdentifier(packet::class)
        val handler = packetHandlers[id] ?: run {
            logger.warn { "Received unhandled packet '$id'" }
            return
        }
        try {
            handler.invoke(packet, sender)
        } catch (exception: Exception) {
            logger.error(exception) { "Error while handling packed $id" }
        }
    }

    companion object {
        private val logger = KotlinLogging.logger {}
    }
}
