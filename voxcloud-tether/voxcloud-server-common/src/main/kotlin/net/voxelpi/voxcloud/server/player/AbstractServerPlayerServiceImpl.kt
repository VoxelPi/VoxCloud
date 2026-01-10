package net.voxelpi.voxcloud.server.player

import net.kyori.adventure.identity.Identified
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityService
import net.voxelpi.voxcloud.cloud.player.AbstractCloudPlayerServiceImpl
import net.voxelpi.voxcloud.server.api.player.ServerPlayerService
import java.util.UUID

abstract class AbstractServerPlayerServiceImpl(
    protected val entityService: CloudEntityService,
) : AbstractCloudPlayerServiceImpl, ServerPlayerService {

    abstract override fun player(uniqueId: UUID): AbstractServerPlayerImpl?

    abstract override fun player(username: String): AbstractServerPlayerImpl?

    abstract override fun player(identity: Identified): AbstractServerPlayerImpl?

    abstract override fun players(): Collection<AbstractServerPlayerImpl>
}
