package net.voxelpi.voxcloud.proxy.player

import net.voxelpi.event.on
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityCategories
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityMonitor
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityService
import net.voxelpi.voxcloud.cloud.api.entity.event.CloudEntityMonitorEvents
import net.voxelpi.voxcloud.cloud.api.instance.InstanceTags
import net.voxelpi.voxcloud.cloud.api.instance.server.ServerTags
import net.voxelpi.voxcloud.cloud.api.util.containsAll
import net.voxelpi.voxcloud.cloud.api.util.containsAny
import net.voxelpi.voxcloud.cloud.config.ProxyConfig
import net.voxelpi.voxcloud.proxy.api.player.ProxyCloudPlayer
import net.voxelpi.voxcloud.proxy.api.player.ProxyCloudPlayerService
import java.util.UUID

class ProxyPlayerQueueService private constructor(
    val entityService: CloudEntityService,
    val playerService: ProxyCloudPlayerService,
    config: ProxyConfig.JoinQueues,
    monitors: Map<String, CloudEntityMonitor>,
) {
    var config: ProxyConfig.JoinQueues = config
        private set

    private val monitors: MutableMap<String, CloudEntityMonitor> = monitors.toMutableMap()

    /**
     * Maps player uuid -> queue id.
     */
    private val queuedPlayers: MutableMap<UUID, String> = mutableMapOf()

    init {
        initializeConfig()
    }

    fun playerJoinQueue(player: ProxyCloudPlayer, queue: String): Result<ProxyConfig.JoinQueues.Queue?> = runCatching {
        require(queue in config.queues) { "Unknown join queue '$queue'. Available: ${config.queues.keys.joinToString(", ")}" }

        // Try direct connect
        monitors[queue]!!.entityIds.firstOrNull()?.let { serverId ->
            player.sendToServer(serverId)
            return@runCatching null
        }

        // Queue player if no server is available.
        queuedPlayers[player.uniqueId] = queue
        config.queues[queue]
    }

    fun playerLeaveQueue(player: ProxyCloudPlayer): ProxyConfig.JoinQueues.Queue? {
        val queueId = queuedPlayers.remove(player.uniqueId) ?: return null
        return config.queues[queueId]
    }

    suspend fun loadConfig(config: ProxyConfig.JoinQueues) {
        val previousMonitors = monitors.toMutableMap()

        // Load new monitors.
        val newMonitors = createMonitors(entityService, config).getOrElse { return }
        monitors.clear()
        monitors.putAll(newMonitors)
        this.config = config

        // Close previous monitors.
        previousMonitors.values.forEach(CloudEntityMonitor::close)

        // Initialize event listeners.
        initializeConfig()
    }

    private fun initializeConfig() {
        for ((queue, monitor) in monitors) {
            monitor.on { event: CloudEntityMonitorEvents.SelectEntity ->
                handleServerStart(queue, event.entityId)
            }
        }

        val handledPlayers = mutableSetOf<UUID>()
        for ((playerUniqueId, queue) in queuedPlayers) {
            val monitor = monitors[queue]!!
            val server = monitor.entityIds.firstOrNull()
                ?: continue

            // Mark player as handled
            handledPlayers.add(playerUniqueId)

            // Handle player
            val player = playerService.player(playerUniqueId) ?: continue
            player.sendToServer(server)
        }
        queuedPlayers.keys.removeAll(handledPlayers)
    }

    private fun handleServerStart(queue: String, server: CloudId) {
        val playerUniqueIds = queuedPlayers.filter { it.value == queue }.keys
        queuedPlayers.keys.removeAll(playerUniqueIds)

        val players = playerUniqueIds.mapNotNull(playerService::player)
        players.forEach { it.sendToServer(server) }
    }

    fun joinQueueIds(): Set<String> {
        return config.queues.keys
    }

    companion object {

        private suspend fun createMonitors(entityService: CloudEntityService, config: ProxyConfig.JoinQueues): Result<Map<String, CloudEntityMonitor>> = runCatching {
            val monitors = mutableMapOf<String, CloudEntityMonitor>()
            for ((id, queueConfig) in config.queues) {
                val monitor = entityService.createEntityMonitor(
                    CloudEntityCategories.SERVER,
                    containsAny(queueConfig.tags) and containsAll(ServerTags.OPEN, InstanceTags.ONLINE),
                    "Queue ${queueConfig.name}"
                ).getOrElse {
                    // Cleanup existing monitors.
                    monitors.values.forEach(CloudEntityMonitor::close)
                    throw IllegalStateException("Failed to create entity monitor for queue $id (${queueConfig.name})", it)
                }
                monitors[id] = monitor
            }
            monitors
        }

        suspend fun create(
            entityService: CloudEntityService,
            playerService: ProxyCloudPlayerService,
            config: ProxyConfig.JoinQueues,
        ): Result<ProxyPlayerQueueService> = runCatching {
            val monitors = createMonitors(entityService, config).getOrThrow()
            ProxyPlayerQueueService(entityService, playerService, config, monitors)
        }
    }
}
