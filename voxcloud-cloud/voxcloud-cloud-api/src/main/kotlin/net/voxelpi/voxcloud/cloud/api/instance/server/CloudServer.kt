package net.voxelpi.voxcloud.cloud.api.instance.server

import net.voxelpi.voxcloud.cloud.api.instance.CloudInstance
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform

/**
 * A server of the cloud.
 */
public interface CloudServer : CloudInstance {

    /**
     * The port of the server.
     */
    public val port: Int

    override val platform: InstancePlatform.Server
}
