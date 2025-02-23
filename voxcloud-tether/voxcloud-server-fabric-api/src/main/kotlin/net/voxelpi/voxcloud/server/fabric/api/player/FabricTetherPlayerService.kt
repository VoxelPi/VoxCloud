package net.voxelpi.voxcloud.server.fabric.api.player

import net.voxelpi.voxcloud.server.api.player.ServerPlayerService
import java.util.UUID

public interface FabricTetherPlayerService : ServerPlayerService {

    override fun player(uniqueId: UUID): FabricTetherPlayer?

    override fun player(username: String): FabricTetherPlayer?

    override fun players(): Collection<FabricTetherPlayer>
}
