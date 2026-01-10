package net.voxelpi.voxcloud.proxy.api.player

import net.kyori.adventure.identity.Identified
import net.voxelpi.voxcloud.cloud.api.player.CloudPlayerService
import java.util.UUID

public interface ProxyPlayerService : CloudPlayerService {

    override fun player(uniqueId: UUID): ProxyPlayer?

    override fun player(username: String): ProxyPlayer?

    override fun player(identity: Identified): ProxyPlayer?

    override fun players(): Collection<ProxyPlayer>
}
