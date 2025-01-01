package net.voxelpi.voxcloud.cloud.api.instance.server

import net.voxelpi.voxcloud.cloud.api.instance.CloudInstance

public interface CloudServer : CloudInstance {

    public val port: Int
}
