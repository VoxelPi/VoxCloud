package net.voxelpi.voxcloud.server.paper.api.player

import net.kyori.adventure.identity.Identified
import net.voxelpi.voxcloud.server.api.player.ServerPlayerService
import org.bukkit.entity.Player
import java.util.UUID

public interface PaperServerPlayerService<out P : PaperServerPlayer> : ServerPlayerService<P> {

    override fun player(uniqueId: UUID): P?

    override fun player(username: String): P?

    override fun player(identity: Identified): P?

    /**
     * Returns the server player corresponding to the given [paperPlayer].
     */
    public fun player(paperPlayer: Player): P

    override fun players(): Collection<P>
}
