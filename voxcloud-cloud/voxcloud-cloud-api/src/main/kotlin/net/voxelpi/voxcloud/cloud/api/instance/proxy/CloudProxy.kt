package net.voxelpi.voxcloud.cloud.api.instance.proxy

import net.voxelpi.voxcloud.cloud.api.instance.CloudInstance

interface CloudProxy : CloudInstance {

    companion object {
        const val SERVICE_NAME = "proxy"
    }
}
