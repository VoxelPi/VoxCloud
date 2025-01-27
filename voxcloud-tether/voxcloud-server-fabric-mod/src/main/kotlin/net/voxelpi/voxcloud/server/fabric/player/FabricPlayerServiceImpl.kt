package net.voxelpi.voxcloud.server.fabric.player

import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents
import net.minecraft.server.MinecraftServer
import net.minecraft.server.network.ServerPlayerEntity
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlayerInfo
import net.voxelpi.voxcloud.cloud.api.instance.InstanceProperties
import net.voxelpi.voxcloud.server.fabric.FabricServerTetherImpl
import net.voxelpi.voxcloud.server.fabric.api.player.FabricPlayerService
import java.util.UUID

class FabricPlayerServiceImpl(
    private val tether: FabricServerTetherImpl,
    private val server: MinecraftServer,
) : FabricPlayerService {

    override val maxPlayerCount: Int = server.maxPlayerCount

    init {
        ServerPlayConnectionEvents.JOIN.register { handler, sender, server ->
            GlobalScope.launch {
                delay(50)
                tether.instance.properties[InstanceProperties.PLAYERS] = server.playerManager.playerList.map { InstancePlayerInfo(it.uuid, it.gameProfile.name) }
            }
        }
        ServerPlayConnectionEvents.DISCONNECT.register { handler, server ->
            GlobalScope.launch {
                delay(50)
                tether.instance.properties[InstanceProperties.PLAYERS] = server.playerManager.playerList.map { InstancePlayerInfo(it.uuid, it.gameProfile.name) }
            }
        }
    }

    override fun player(uniqueId: UUID): FabricPlayerImpl? {
        val minecraftPlayer = server.playerManager.getPlayer(uniqueId) ?: return null
        return FabricPlayerImpl(minecraftPlayer)
    }

    override fun player(username: String): FabricPlayerImpl? {
        val minecraftPlayer = server.playerManager.getPlayer(username) ?: return null
        return FabricPlayerImpl(minecraftPlayer)
    }

    fun player(minecraftPlayer: ServerPlayerEntity): FabricPlayerImpl {
        return FabricPlayerImpl(minecraftPlayer)
    }

    override fun players(): Collection<FabricPlayerImpl> {
        return server.playerManager.playerList.map { FabricPlayerImpl(it) }
    }
}
