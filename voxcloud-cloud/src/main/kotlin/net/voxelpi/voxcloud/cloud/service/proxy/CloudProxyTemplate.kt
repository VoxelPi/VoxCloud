package net.voxelpi.voxcloud.cloud.service.proxy

import net.voxelpi.voxcloud.cloud.service.CloudServiceTemplate

data class CloudProxyTemplate(
    override val id: String,
    override val name: String,
    override val includes: List<String>,
) : CloudServiceTemplate
