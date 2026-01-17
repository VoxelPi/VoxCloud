package net.voxelpi.voxcloud.server.fabric.api.player

import net.kyori.adventure.identity.Identified
import net.voxelpi.voxcloud.server.api.player.ServerPlayerService
import java.util.UUID

public interface FabricServerPlayerService<out P : FabricServerPlayer> : ServerPlayerService<P> {

    override fun player(uniqueId: UUID): P?

    override fun player(username: String): P?

    override fun player(identity: Identified): P?

    /**
     * Returns the server player corresponding to the given [minecraftPlayer].
     */
    public fun player(minecraftPlayer: net.minecraft.server.level.ServerPlayer): P

    override fun players(): Collection<P>
}
