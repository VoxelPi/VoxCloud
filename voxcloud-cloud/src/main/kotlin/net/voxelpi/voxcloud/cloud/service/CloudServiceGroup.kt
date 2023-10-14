package net.voxelpi.voxcloud.cloud.service

import net.voxelpi.voxcloud.api.service.NetworkServiceGroup
import net.voxelpi.voxcloud.cloud.util.PaperMCDownloadsAPI

interface CloudServiceGroup : NetworkServiceGroup {

    val software: PaperMCDownloadsAPI.ProjectSoftware
}
