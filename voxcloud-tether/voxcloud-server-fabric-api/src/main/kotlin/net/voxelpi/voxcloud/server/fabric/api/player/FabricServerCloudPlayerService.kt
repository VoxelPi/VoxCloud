package net.voxelpi.voxcloud.server.fabric.api.player

import net.voxelpi.voxcloud.server.api.player.ServerCloudPlayerService
import java.util.UUID

public interface FabricServerCloudPlayerService : ServerCloudPlayerService {

    override fun serverPlayer(uniqueId: UUID): FabricServerPlayer?

    override fun serverPlayer(username: String): FabricServerPlayer?

    /**
     * Returns the server player represented by the given [player].
     */
    public fun serverPlayer(minecraftPlayer: net.minecraft.server.level.ServerPlayer): FabricServerPlayer?

    override fun serverPlayers(): Collection<FabricServerPlayer>
}
