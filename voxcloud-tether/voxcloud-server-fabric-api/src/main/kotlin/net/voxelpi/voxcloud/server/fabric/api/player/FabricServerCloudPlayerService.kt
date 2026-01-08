package net.voxelpi.voxcloud.server.fabric.api.player

import net.kyori.adventure.identity.Identified
import net.voxelpi.voxcloud.server.api.player.ServerCloudPlayerService
import java.util.UUID

public interface FabricServerCloudPlayerService : ServerCloudPlayerService {

    override fun serverPlayer(uniqueId: UUID): FabricServerPlayer?

    override fun serverPlayer(username: String): FabricServerPlayer?

    override fun serverPlayer(identity: Identified): FabricServerPlayer?

    /**
     * Returns the server player represented by the given [player].
     */
    public fun serverPlayer(minecraftPlayer: net.minecraft.server.level.ServerPlayer): FabricServerPlayer?

    override fun serverPlayers(): Collection<FabricServerPlayer>
}
