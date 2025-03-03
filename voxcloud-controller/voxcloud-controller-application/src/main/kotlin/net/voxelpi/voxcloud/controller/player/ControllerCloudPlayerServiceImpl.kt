package net.voxelpi.voxcloud.controller.player

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.cache.CloudCache
import net.voxelpi.voxcloud.cloud.api.storage.property.MonitoredPropertyMap
import net.voxelpi.voxcloud.cloud.api.storage.tag.MonitoredTagSet
import net.voxelpi.voxcloud.cloud.cache.VoxCloudCacheKeys
import net.voxelpi.voxcloud.cloud.link.protocol.controllerbound.ControllerBoundPlayerJoinPacket
import net.voxelpi.voxcloud.cloud.link.protocol.controllerbound.ControllerBoundPlayerQuitPacket
import net.voxelpi.voxcloud.cloud.player.CloudPlayerServiceImpl
import net.voxelpi.voxcloud.controller.ControllerImpl
import net.voxelpi.voxcloud.controller.api.link.ControllerCloudLink
import net.voxelpi.voxcloud.controller.api.link.registerHandler
import net.voxelpi.voxcloud.controller.api.player.ControllerCloudPlayerService
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

class ControllerCloudPlayerServiceImpl(
    private val controller: ControllerImpl,
    private val cloudCache: CloudCache,
    private val cloudLink: ControllerCloudLink,
) : ControllerCloudPlayerService, CloudPlayerServiceImpl {

    private val players: ConcurrentHashMap<UUID, ControllerCloudPlayerImpl> = ConcurrentHashMap()

    init {
        cloudLink.registerHandler { packet: ControllerBoundPlayerJoinPacket, _ ->
            controller.coroutineScope.launch(Dispatchers.IO) {
                registerPlayer(packet.uniqueId, packet.username)
            }
        }
        cloudLink.registerHandler { packet: ControllerBoundPlayerQuitPacket, _ ->
            controller.coroutineScope.launch(Dispatchers.IO) {
                unregisterPlayer(packet.uniqueId, packet.username)
            }
        }
    }

    private suspend fun registerPlayer(uniqueId: UUID, username: String) {
        val properties = MonitoredPropertyMap.load(
            cloudCache,
            VoxCloudCacheKeys.playerProperties(uniqueId),
            false,
        )
        val tags = MonitoredTagSet.load(
            cloudCache,
            "player",
            CloudId.Simple(uniqueId, username),
            unwatchOnDelete = false,
        )

        val player = ControllerCloudPlayerImpl(uniqueId, username, properties, tags)
        this.players[player.uniqueId] = player
    }

    private suspend fun unregisterPlayer(uniqueId: UUID, username: String) {
        val player = players.remove(uniqueId) ?: return
        player.cleanup()
    }

    override fun isOnline(uniqueId: UUID): Boolean {
        return players.containsKey(uniqueId)
    }

    override fun isOnline(username: String): Boolean {
        return players.values.any { it.username == username }
    }

    override fun player(uniqueId: UUID): ControllerCloudPlayerImpl? {
        return players[uniqueId]
    }

    override fun player(username: String): ControllerCloudPlayerImpl? {
        return players.values.find { it.username == username }
    }

    override fun players(): Collection<ControllerCloudPlayerImpl> {
        return players.values
    }
}
