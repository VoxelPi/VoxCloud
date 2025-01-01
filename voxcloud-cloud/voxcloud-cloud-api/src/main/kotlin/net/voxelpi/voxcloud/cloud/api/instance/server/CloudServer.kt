package net.voxelpi.voxcloud.cloud.api.instance.server

import net.voxelpi.voxcloud.cloud.api.instance.CloudInstance

public interface CloudServer : CloudInstance {

    public val name: String

    public val port: Int
}
