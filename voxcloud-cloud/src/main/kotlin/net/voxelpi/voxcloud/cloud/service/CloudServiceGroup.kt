package net.voxelpi.voxcloud.cloud.service

import net.voxelpi.voxcloud.cloud.util.PaperMCDownloadsAPI
import net.voxelpi.voxcloud.network.api.service.NetworkServiceGroup

interface CloudServiceGroup : NetworkServiceGroup {

    val software: PaperMCDownloadsAPI.ProjectSoftware
}
