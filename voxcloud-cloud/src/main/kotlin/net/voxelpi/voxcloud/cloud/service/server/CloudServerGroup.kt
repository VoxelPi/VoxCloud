package net.voxelpi.voxcloud.cloud.service.server

import net.voxelpi.voxcloud.api.service.server.NetworkServerGroup
import net.voxelpi.voxcloud.cloud.service.CloudServiceGroup

data class CloudServerGroup(
    override val id: String,
    override val name: String,
) : CloudServiceGroup, NetworkServerGroup
