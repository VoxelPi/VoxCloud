package net.voxelpi.voxcloud.controller.link

import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.rabbitmq.client.Channel
import io.github.oshai.kotlinlogging.KotlinLogging
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.instance.CloudInstanceLifecycleState
import net.voxelpi.voxcloud.cloud.link.Heartbeat
import net.voxelpi.voxcloud.cloud.link.RabbitMQClient
import net.voxelpi.voxcloud.controller.instance.ControllerInstanceService
import java.io.IOException
import java.util.Timer
import kotlin.concurrent.fixedRateTimer

class ControllerHeartbeat(
    client: RabbitMQClient,
    config: Config,
    private var instanceService: ControllerInstanceService,
) : Heartbeat(client, config) {

    private var heartbeatSenderTask: Timer? = null
    private var heartbeatMonitorTask: Timer? = null

    override fun setupChannel(channel: Channel) {
        channel.queueDeclare(INSTANCE_HEARTBEAT_INBOX_QUEUE_ID, false, true, true, null)
        channel.queueBind(INSTANCE_HEARTBEAT_INBOX_QUEUE_ID, INSTANCE_HEARTBEAT_EXCHANGE_ID, "")

        // Listen to the created queue
        channel.basicConsume(
            INSTANCE_HEARTBEAT_INBOX_QUEUE_ID,
            true,
            "controller-heartbeat-receiver",
            { consumerTag, message ->
                val packet = JsonParser.parseString(message.body.toString(Charsets.UTF_8)).asJsonObject
                val id = CloudId.fromQualifier(packet["id"].asString)
                val time = packet["time"].asLong
                handleInstanceHeartbeat(id, time)
            },
            { consumerTag -> }
        )
    }

    /**
     * Starts the heartbeat.
     */
    fun start() {
        // Setup messaging.
        setup()

        // Setup tasks.
        heartbeatSenderTask = fixedRateTimer("heartbeat", daemon = true, initialDelay = 0, period = config.interval * 1000) {
            sendCloudHeartbeat()
        }
        heartbeatMonitorTask = fixedRateTimer("heartbeat-receiver", daemon = true, period = config.interval * 450) {
            for (instance in instanceService.instances()) {
                if (instance.lifecycleState != CloudInstanceLifecycleState.STARTED) {
                    continue
                }

                val timeout = (System.currentTimeMillis() - instance.lastHeartbeatTime) >= (config.timeout * 1000)
                if (timeout) {
                    logger.error { "Heartbeat of instance ${instance.name} has a timeout" }
                    instance.process.stop()
                }
            }
        }
    }

    /**
     * Stops the heartbeat.
     */
    fun stop() {
        heartbeatSenderTask?.cancel()
        heartbeatMonitorTask?.cancel()
    }

    /**
     * Sends a heartbeat to all connected instances.
     */
    fun sendCloudHeartbeat(): Result<Unit> {
        if (channel == null) {
            return Result.failure(IllegalStateException("RabbitMQ client is not connected"))
        }

        // Create message.
        val packet = JsonObject()
        packet.addProperty("time", System.currentTimeMillis())
        val message = packet.toString().toByteArray(Charsets.UTF_8)

        // Send message.
        try {
            channel!!.basicPublish(CLOUD_HEARTBEAT_EXCHANGE_ID, "", null, message)
            return Result.success(Unit)
        } catch (exception: Throwable) {
            return Result.failure(IOException("Failed to send heartbeat", exception))
        }
    }

    private fun handleInstanceHeartbeat(instanceId: CloudId, time: Long) {
        instanceService.instance(instanceId)?.lastHeartbeatTime = time
//        logger.info { "Received heart beat from '$instanceId' (${Instant.ofEpochMilli(time)})" }
    }

    companion object {
        private const val INSTANCE_HEARTBEAT_INBOX_QUEUE_ID = "instance_heartbeat_inbox"

        private val logger = KotlinLogging.logger {}
    }
}
