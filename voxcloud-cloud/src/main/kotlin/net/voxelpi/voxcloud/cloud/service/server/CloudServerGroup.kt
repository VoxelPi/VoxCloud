package net.voxelpi.voxcloud.cloud.service.server

import net.voxelpi.voxcloud.cloud.service.CloudServiceGroup
import net.voxelpi.voxcloud.cloud.util.PaperMCDownloadsAPI
import net.voxelpi.voxcloud.network.api.service.server.NetworkServerGroup

data class CloudServerGroup(
    override val id: String,
    override val name: String,
    override val software: PaperMCDownloadsAPI.ProjectSoftware,
) : CloudServiceGroup, NetworkServerGroup
