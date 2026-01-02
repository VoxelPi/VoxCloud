package net.voxelpi.voxcloud.controller.player

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityService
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
    private val entityService: CloudEntityService,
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

    private suspend fun registerPlayer(uniqueId: UUID, username: String): Result<Unit> = runCatching {
        val id = CloudId.Simple(uniqueId, username)
        val player = ControllerCloudPlayerImpl.load(id, entityService).getOrThrow()
            ?: throw IllegalStateException("Unable to load player data of player $id")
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
        return players.values.any { it.name == username }
    }

    override fun player(uniqueId: UUID): ControllerCloudPlayerImpl? {
        return players[uniqueId]
    }

    override fun player(username: String): ControllerCloudPlayerImpl? {
        return players.values.find { it.name == username }
    }

    override fun players(): Collection<ControllerCloudPlayerImpl> {
        return players.values
    }
}
