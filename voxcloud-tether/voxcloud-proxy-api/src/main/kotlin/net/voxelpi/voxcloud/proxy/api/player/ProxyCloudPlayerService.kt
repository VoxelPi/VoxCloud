package net.voxelpi.voxcloud.proxy.api.player

import net.voxelpi.voxcloud.cloud.api.player.CloudPlayerService
import java.util.UUID

public interface ProxyCloudPlayerService : CloudPlayerService {

    override fun player(uniqueId: UUID): ProxyCloudPlayer?

    override fun player(username: String): ProxyCloudPlayer?

    override fun players(): Collection<ProxyCloudPlayer>
}
