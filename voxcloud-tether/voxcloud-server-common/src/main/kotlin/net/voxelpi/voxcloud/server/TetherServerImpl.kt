package net.voxelpi.voxcloud.server

import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.entity.monitor.CloudEntitySubscription
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.cloud.api.instance.server.ServerTags
import net.voxelpi.voxcloud.cloud.instance.server.CloudServerImpl
import net.voxelpi.voxcloud.server.api.TetherServer
import net.voxelpi.voxcloud.tether.TetherInstanceImpl

class TetherServerImpl(
    id: CloudId,
    override val entity: CloudEntitySubscription,
    override val platform: InstancePlatform.Server,
) : TetherInstanceImpl(id), CloudServerImpl, TetherServer {

    override suspend fun markAsOpen() {
        tags.add(ServerTags.OPEN)
    }

    override suspend fun markAsClosed() {
        tags.remove(ServerTags.OPEN)
    }

    fun cleanup() {
        entity.close()
    }
}
