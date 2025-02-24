package net.voxelpi.voxcloud.proxy.player

import net.voxelpi.voxcloud.cloud.player.CloudPlayerServiceImpl
import net.voxelpi.voxcloud.proxy.api.player.ProxyCloudPlayerService
import java.util.UUID

abstract class ProxyCloudPlayerServiceImpl : ProxyCloudPlayerService, CloudPlayerServiceImpl {

    abstract override fun player(uniqueId: UUID): ProxyCloudPlayerImpl?

    abstract override fun player(username: String): ProxyCloudPlayerImpl?

    abstract override fun players(): Collection<ProxyCloudPlayerImpl>
}
