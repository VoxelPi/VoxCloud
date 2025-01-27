package net.voxelpi.voxcloud.server.fabric.api.player

import net.voxelpi.voxcloud.server.api.player.ServerTetherPlayerService
import java.util.UUID

public interface FabricTetherPlayerService : ServerTetherPlayerService {

    override fun player(uniqueId: UUID): FabricTetherPlayer?

    override fun player(username: String): FabricTetherPlayer?

    override fun players(): Collection<FabricTetherPlayer>
}
