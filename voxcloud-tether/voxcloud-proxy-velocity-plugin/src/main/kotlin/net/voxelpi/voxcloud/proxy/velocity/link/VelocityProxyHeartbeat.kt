package net.voxelpi.voxcloud.proxy.velocity.link

import com.velocitypowered.api.proxy.ProxyServer
import com.velocitypowered.api.scheduler.ScheduledTask
import net.kyori.adventure.text.Component
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.link.RabbitMQClient
import net.voxelpi.voxcloud.proxy.velocity.VelocityProxyTetherPlugin
import net.voxelpi.voxcloud.tether.link.InstanceHeartbeat
import org.slf4j.Logger
import java.time.Duration

class VelocityProxyHeartbeat(
    client: RabbitMQClient,
    config: Config,
    instanceId: CloudId,
    logger: Logger,
    private val proxy: ProxyServer,
    private val plugin: VelocityProxyTetherPlugin,
) : InstanceHeartbeat(client, config, instanceId, logger) {

    private var heartbeatSenderTask: ScheduledTask? = null
    private var heartbeatMonitorTask: ScheduledTask? = null

    override fun start() {
        // Setup messaging.
        setup()

        // Setup tasks.
        heartbeatSenderTask = proxy.scheduler.buildTask(plugin) { task ->
            // Send own instance heartbeat.
            sendInstanceHeartbeat()
        }.repeat(Duration.ofSeconds(config.interval)).schedule()
        heartbeatMonitorTask = proxy.scheduler.buildTask(plugin) { task ->
            // Stop the proxy if the controller heartbeat is dead.
            if (isDead()) {
                logger.error("Controller heartbeat time out")
                proxy.shutdown(Component.text("Cloud controller heartbeat timeout"))
            }
        }.repeat(Duration.ofMillis(config.interval * 450)).schedule()
    }

    override fun stop() {
        heartbeatSenderTask?.cancel()
        heartbeatMonitorTask?.cancel()
    }
}
