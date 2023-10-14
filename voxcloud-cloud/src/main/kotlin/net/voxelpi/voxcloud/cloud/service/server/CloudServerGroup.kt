package net.voxelpi.voxcloud.cloud.service.server

import net.voxelpi.voxcloud.api.service.server.NetworkServerGroup
import net.voxelpi.voxcloud.cloud.service.CloudServiceGroup
import net.voxelpi.voxcloud.cloud.util.PaperMCDownloadsAPI

data class CloudServerGroup(
    override val id: String,
    override val name: String,
    override val software: PaperMCDownloadsAPI.ProjectSoftware,
) : CloudServiceGroup, NetworkServerGroup
