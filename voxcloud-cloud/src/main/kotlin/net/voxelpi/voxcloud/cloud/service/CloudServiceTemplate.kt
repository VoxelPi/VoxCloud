package net.voxelpi.voxcloud.cloud.service

import net.voxelpi.voxcloud.network.api.service.NetworkServiceGroup

interface CloudServiceTemplate : NetworkServiceGroup {

    val includes: List<String>
}
