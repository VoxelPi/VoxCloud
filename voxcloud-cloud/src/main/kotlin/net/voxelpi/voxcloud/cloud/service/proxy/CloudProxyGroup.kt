package net.voxelpi.voxcloud.cloud.service.proxy

import net.voxelpi.voxcloud.api.service.NetworkServiceId
import net.voxelpi.voxcloud.api.service.proxy.NetworkProxyGroup
import net.voxelpi.voxcloud.cloud.service.CloudServiceGroup
import net.voxelpi.voxcloud.cloud.util.PaperMCDownloadsAPI
import java.util.UUID

data class CloudProxyGroup(
    override val id: String,
    override val name: String,
    override val software: PaperMCDownloadsAPI.ProjectSoftware,
) : CloudServiceGroup, NetworkProxyGroup
