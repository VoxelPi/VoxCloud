package net.voxelpi.voxcloud.server.fabric.link

import net.minecraft.server.MinecraftServer
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.link.RabbitMQClient
import net.voxelpi.voxcloud.tether.link.InstanceHeartbeat
import org.slf4j.Logger
import java.util.Timer
import kotlin.concurrent.fixedRateTimer

class FabricServerHeartbeat(
    client: RabbitMQClient,
    config: Config,
    instanceId: CloudId,
    logger: Logger,
    private val server: MinecraftServer,
) : InstanceHeartbeat(client, config, instanceId, logger) {

    private var heartbeatSenderTask: Timer? = null
    private var heartbeatMonitorTask: Timer? = null

    override fun start() {
        // Setup messaging.
        setup()

        // Setup tasks.
        heartbeatSenderTask = fixedRateTimer("heartbeat", daemon = true, initialDelay = 0, period = config.interval * 1000) {
            // Send own instance heartbeat.
            sendInstanceHeartbeat()
        }
        heartbeatMonitorTask = fixedRateTimer("heartbeat-receiver", daemon = true, period = config.interval * 450) {
            // Stop the server if the controller heartbeat is dead.
            if (isDead()) {
                logger.error("Controller heartbeat time out")
                server.stopServer()
            }
        }
    }

    override fun stop() {
        heartbeatSenderTask?.cancel()
        heartbeatMonitorTask?.cancel()
    }
}
