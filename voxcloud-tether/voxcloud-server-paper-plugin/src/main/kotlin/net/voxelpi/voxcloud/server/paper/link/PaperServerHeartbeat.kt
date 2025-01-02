package net.voxelpi.voxcloud.server.paper.link

import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.link.RabbitMQClient
import net.voxelpi.voxcloud.server.paper.PaperServerTetherPlugin
import net.voxelpi.voxcloud.tether.link.InstanceHeartbeat
import org.bukkit.Server
import org.bukkit.scheduler.BukkitRunnable
import org.bukkit.scheduler.BukkitTask
import org.slf4j.Logger

class PaperServerHeartbeat(
    client: RabbitMQClient,
    config: Config,
    instanceId: CloudId,
    logger: Logger,
    private val server: Server,
    private val plugin: PaperServerTetherPlugin,
) : InstanceHeartbeat(client, config, instanceId, logger) {

    private var heartbeatSenderTask: BukkitTask? = null
    private var heartbeatMointorTask: BukkitTask? = null

    override fun start() {
        // Setup messaging.
        setup()

        // Setup tasks.
        heartbeatSenderTask = object : BukkitRunnable() {
            override fun run() {
                // Send own instance heartbeat.
                sendInstanceHeartbeat()
            }
        }.runTaskTimerAsynchronously(plugin, 0L, config.interval * 20)
        heartbeatMointorTask = object : BukkitRunnable() {
            override fun run() {
                // Stop the server if the controller heartbeat is dead.
                if (isDead()) {
                    logger.error("Controller heartbeat time out")
                    server.shutdown()
                }
            }
        }.runTaskTimer(plugin, 0L, config.interval * 9) // twice as often so * 20 * 9/20
    }

    override fun stop() {
        heartbeatSenderTask?.cancel()
        heartbeatMointorTask?.cancel()
    }
}
