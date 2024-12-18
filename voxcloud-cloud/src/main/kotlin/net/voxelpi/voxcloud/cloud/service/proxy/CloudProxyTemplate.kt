package net.voxelpi.voxcloud.cloud.service.proxy

import net.voxelpi.voxcloud.cloud.service.CloudServiceTemplate
import net.voxelpi.voxcloud.network.api.service.proxy.NetworkProxyGroup

data class CloudProxyTemplate(
    override val id: String,
    override val name: String,
    override val includes: List<String>,
) : CloudServiceTemplate, NetworkProxyGroup
