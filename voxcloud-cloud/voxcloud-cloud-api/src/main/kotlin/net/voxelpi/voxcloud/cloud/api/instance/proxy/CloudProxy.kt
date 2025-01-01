package net.voxelpi.voxcloud.cloud.api.instance.proxy

import net.voxelpi.voxcloud.cloud.api.instance.CloudInstance

public interface CloudProxy : CloudInstance {

    public companion object {
        public const val SERVICE_NAME: String = "proxy"
    }
}
