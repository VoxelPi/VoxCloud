package net.voxelpi.voxcloud.proxy.api.player

import net.kyori.adventure.identity.Identified
import net.voxelpi.voxcloud.cloud.api.player.CloudPlayerService
import java.util.UUID

public interface ProxyPlayerService<out P : ProxyPlayer> : CloudPlayerService {

    override fun player(uniqueId: UUID): P?

    override fun player(username: String): P?

    override fun player(identity: Identified): P?

    override fun players(): Collection<P>
}
