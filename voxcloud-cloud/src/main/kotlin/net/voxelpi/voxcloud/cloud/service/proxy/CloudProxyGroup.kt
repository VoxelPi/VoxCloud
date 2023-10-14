package net.voxelpi.voxcloud.cloud.service.proxy

import net.voxelpi.voxcloud.api.service.proxy.NetworkProxyGroup
import net.voxelpi.voxcloud.cloud.service.CloudServiceGroup
import net.voxelpi.voxcloud.cloud.util.PaperMCDownloadsAPI

data class CloudProxyGroup(
    override val id: String,
    override val name: String,
    val software: PaperMCDownloadsAPI.ProjectSoftware,
) : CloudServiceGroup, NetworkProxyGroup {
}
