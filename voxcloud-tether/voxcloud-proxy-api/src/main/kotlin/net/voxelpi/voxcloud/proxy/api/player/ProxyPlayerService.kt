package net.voxelpi.voxcloud.proxy.api.player

import net.voxelpi.voxcloud.tether.api.player.InstancePlayerService
import java.util.UUID

public interface ProxyPlayerService : InstancePlayerService {

    override fun player(uniqueId: UUID): ProxyPlayer?

    override fun player(username: String): ProxyPlayer?

    override fun players(): Collection<ProxyPlayer>
}
