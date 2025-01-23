package net.voxelpi.voxcloud.server.fabric.player

import net.minecraft.server.MinecraftServer
import net.minecraft.server.network.ServerPlayerEntity
import net.voxelpi.voxcloud.server.fabric.api.player.FabricPlayerService
import java.util.UUID

class FabricPlayerServiceImpl(
    private val server: MinecraftServer,
) : FabricPlayerService {

    override val maxPlayerCount: Int = server.maxPlayerCount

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
