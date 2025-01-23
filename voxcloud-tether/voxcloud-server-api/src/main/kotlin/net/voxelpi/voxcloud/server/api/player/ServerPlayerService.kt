package net.voxelpi.voxcloud.server.api.player

import net.voxelpi.voxcloud.tether.api.player.InstancePlayerService
import java.util.UUID

public interface ServerPlayerService : InstancePlayerService {

    /**
     * The maximum number of players that can be on this server.
     */
    public val maxPlayerCount: Int

    override fun player(uniqueId: UUID): ServerPlayer?

    override fun player(username: String): ServerPlayer?

    override fun players(): Collection<ServerPlayer>
}
