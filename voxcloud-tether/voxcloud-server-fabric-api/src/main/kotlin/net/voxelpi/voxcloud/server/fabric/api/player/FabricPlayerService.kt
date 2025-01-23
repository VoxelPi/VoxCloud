package net.voxelpi.voxcloud.server.fabric.api.player

import net.voxelpi.voxcloud.server.api.player.ServerPlayerService
import java.util.UUID

public interface FabricPlayerService : ServerPlayerService {

    override fun player(uniqueId: UUID): FabricPlayer?

    override fun player(username: String): FabricPlayer?

    override fun players(): Collection<FabricPlayer>
}
