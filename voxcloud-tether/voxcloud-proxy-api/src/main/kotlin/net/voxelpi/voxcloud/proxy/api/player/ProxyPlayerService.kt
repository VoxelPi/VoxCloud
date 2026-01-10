package net.voxelpi.voxcloud.proxy.api.player

import net.kyori.adventure.identity.Identified
import net.voxelpi.voxcloud.cloud.api.player.CloudPlayerService
import java.util.UUID

public interface ProxyCloudPlayerService : CloudPlayerService {

    override fun player(uniqueId: UUID): ProxyCloudPlayer?

    override fun player(username: String): ProxyCloudPlayer?

    override fun player(identity: Identified): ProxyCloudPlayer?

    override fun players(): Collection<ProxyCloudPlayer>
}
