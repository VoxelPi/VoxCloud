package net.voxelpi.voxcloud.server.api

import net.voxelpi.voxcloud.cloud.api.instance.server.CloudServer
import net.voxelpi.voxcloud.server.api.instance.ServerInstanceService
import net.voxelpi.voxcloud.server.api.player.ServerPlayerService
import net.voxelpi.voxcloud.tether.api.InstanceContext

public interface ServerContext : InstanceContext, CloudServer {

    public val playerService: ServerPlayerService<*>

    public val instanceService: ServerInstanceService

    public suspend fun markAsOpen()

    public suspend fun markAsClosed()
}
