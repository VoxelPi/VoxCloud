package net.voxelpi.voxcloud.cloud.api.instance.server

import net.voxelpi.voxcloud.cloud.api.instance.CloudInstance

/**
 * A server of the cloud.
 */
public interface CloudServer : CloudInstance {

    /**
     * The port of the server.
     */
    public val port: Int
}
