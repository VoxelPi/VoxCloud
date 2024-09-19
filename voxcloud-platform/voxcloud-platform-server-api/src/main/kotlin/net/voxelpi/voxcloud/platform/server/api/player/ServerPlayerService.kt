package net.voxelpi.voxcloud.platform.server.api.player

import net.voxelpi.voxcloud.platform.api.player.ServicePlayerService
import java.util.UUID

interface ServerPlayerService : ServicePlayerService {

    override fun player(uniqueId: UUID): ServerPlayer?

    override fun player(username: String): ServerPlayer?
}
