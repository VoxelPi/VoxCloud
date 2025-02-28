package net.voxelpi.voxcloud.server.api

import net.voxelpi.voxcloud.cloud.api.instance.server.CloudServer
import net.voxelpi.voxcloud.tether.api.TetherInstance

public interface TetherServer : TetherInstance, CloudServer {

    public suspend fun markAsOpen()

    public suspend fun markAsClosed()
}
