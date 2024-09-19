package net.voxelpi.voxcloud.platform.proxy.api.player

import net.voxelpi.voxcloud.platform.api.player.ServicePlayerService
import java.util.UUID

interface ProxyPlayerService : ServicePlayerService {

    override fun player(uniqueId: UUID): ProxyPlayer?

    override fun player(username: String): ProxyPlayer?
}
