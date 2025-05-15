package net.voxelpi.voxcloud.server.fabric.api.player

import net.minecraft.server.network.ServerPlayerEntity
import net.voxelpi.voxcloud.server.api.player.ServerCloudPlayerService
import java.util.UUID

public interface FabricServerCloudPlayerService : ServerCloudPlayerService {

    override fun serverPlayer(uniqueId: UUID): FabricServerPlayer?

    override fun serverPlayer(username: String): FabricServerPlayer?

    /**
     * Returns the server player represented by the given [player].
     */
    public fun serverPlayer(minecraftPlayer: ServerPlayerEntity): FabricServerPlayer?

    override fun serverPlayers(): Collection<FabricServerPlayer>
}
