package net.voxelpi.voxcloud.server.api.player

import net.voxelpi.voxcloud.tether.api.player.InstancePlayerService
import java.util.UUID

public interface ServerPlayerService : InstancePlayerService {

    override fun player(uniqueId: UUID): ServerPlayer?

    override fun player(username: String): ServerPlayer?
}
