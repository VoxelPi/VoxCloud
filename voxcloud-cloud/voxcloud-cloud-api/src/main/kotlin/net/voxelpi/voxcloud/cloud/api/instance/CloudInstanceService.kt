package net.voxelpi.voxcloud.cloud.api.instance

import net.voxelpi.voxcloud.cloud.api.instance.proxy.CloudProxy
import net.voxelpi.voxcloud.cloud.api.instance.server.CloudServer

interface CloudInstanceService {

    fun proxy(): CloudProxy

    fun servers(): Collection<CloudServer>

    fun server(groupId: String, index: Int): CloudServer?
}
