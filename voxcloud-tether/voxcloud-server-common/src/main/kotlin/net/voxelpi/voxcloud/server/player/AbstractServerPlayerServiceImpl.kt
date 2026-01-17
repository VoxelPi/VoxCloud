package net.voxelpi.voxcloud.server.player

import net.kyori.adventure.identity.Identified
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityService
import net.voxelpi.voxcloud.cloud.player.AbstractCloudPlayerServiceImpl
import net.voxelpi.voxcloud.server.api.player.ServerPlayerService
import java.util.UUID

abstract class AbstractServerPlayerServiceImpl<out P : AbstractServerPlayerImpl>(
    protected val entityService: CloudEntityService,
) : AbstractCloudPlayerServiceImpl, ServerPlayerService<P> {

    abstract override fun player(uniqueId: UUID): P?

    abstract override fun player(username: String): P?

    abstract override fun player(identity: Identified): P?

    abstract override fun players(): Collection<P>
}
