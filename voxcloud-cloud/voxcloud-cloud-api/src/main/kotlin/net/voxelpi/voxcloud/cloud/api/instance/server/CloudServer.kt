package net.voxelpi.voxcloud.cloud.api.instance.server

import net.voxelpi.voxcloud.cloud.api.instance.CloudInstance
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform

/**
 * A server of the cloud.
 */
public interface CloudServer : CloudInstance {

    override val platform: InstancePlatform.Server
}
