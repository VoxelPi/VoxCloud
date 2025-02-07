package net.voxelpi.voxcloud.proxy.api.player

import net.voxelpi.voxcloud.tether.api.player.TetherPlayerService
import java.util.UUID

public interface ProxyTetherPlayerService<P : Any> : TetherPlayerService {

    override fun player(uniqueId: UUID): ProxyTetherPlayer?

    override fun player(username: String): ProxyTetherPlayer?

    override fun players(): Collection<ProxyTetherPlayer>
}
