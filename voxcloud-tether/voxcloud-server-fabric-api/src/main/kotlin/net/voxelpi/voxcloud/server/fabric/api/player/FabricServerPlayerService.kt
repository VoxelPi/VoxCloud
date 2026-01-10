package net.voxelpi.voxcloud.server.fabric.api.player

import net.kyori.adventure.identity.Identified
import net.voxelpi.voxcloud.server.api.player.ServerPlayerService
import java.util.UUID

public interface FabricServerPlayerService : ServerPlayerService {

    override fun player(uniqueId: UUID): FabricServerPlayer?

    override fun player(username: String): FabricServerPlayer?

    override fun player(identity: Identified): FabricServerPlayer?

    /**
     * Returns the server player corresponding to the given [minecraftPlayer].
     */
    public fun player(minecraftPlayer: net.minecraft.server.level.ServerPlayer): FabricServerPlayer

    override fun players(): Collection<FabricServerPlayer>
}
