package net.voxelpi.voxcloud.cloud.service.server

import net.voxelpi.voxcloud.cloud.service.CloudServiceTemplate
import net.voxelpi.voxcloud.network.api.service.server.NetworkServerGroup

data class CloudServerTemplate(
    override val id: String,
    override val name: String,
    override val includes: List<String>,
) : CloudServiceTemplate, NetworkServerGroup
