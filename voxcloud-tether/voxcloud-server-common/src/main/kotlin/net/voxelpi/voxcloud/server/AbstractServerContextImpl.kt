package net.voxelpi.voxcloud.server

import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.cloud.api.instance.server.ServerTags
import net.voxelpi.voxcloud.cloud.instance.server.AbstractCloudServerImpl
import net.voxelpi.voxcloud.server.adventure.CloudPlayerAudienceHandler
import net.voxelpi.voxcloud.server.api.ServerContext
import net.voxelpi.voxcloud.server.instance.ServerInstanceServiceImpl
import net.voxelpi.voxcloud.server.player.AbstractServerPlayerServiceImpl

abstract class AbstractServerContextImpl(
    open val tether: ServerTetherImpl,
    override val platform: InstancePlatform.Server,
) : ServerContext, AbstractCloudServerImpl {

    override val id: CloudId
        get() = tether.id

    abstract override val playerService: AbstractServerPlayerServiceImpl

    abstract override val instanceService: ServerInstanceServiceImpl

    abstract val cloudPlayerAudienceHandler: CloudPlayerAudienceHandler

    override suspend fun markAsOpen() {
        tags.add(ServerTags.OPEN)
    }

    override suspend fun markAsClosed() {
        tags.remove(ServerTags.OPEN)
    }

    open fun cleanup() {}
}
