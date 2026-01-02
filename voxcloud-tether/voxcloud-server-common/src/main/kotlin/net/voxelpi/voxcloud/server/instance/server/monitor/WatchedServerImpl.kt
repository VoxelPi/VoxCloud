package net.voxelpi.voxcloud.server.instance.server.monitor

import net.voxelpi.voxcloud.cloud.api.entity.CloudEntity
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.cloud.api.instance.server.ServerProperties
import net.voxelpi.voxcloud.cloud.instance.server.CloudServerImpl
import net.voxelpi.voxcloud.server.api.instance.server.WatchedServer

class WatchedServerImpl(
    override val entity: CloudEntity,
) : WatchedServer, CloudServerImpl {

    override val platform: InstancePlatform.Server
        get() = properties[ServerProperties.PLATFORM]!!
}
