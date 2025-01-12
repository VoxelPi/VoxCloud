package net.voxelpi.voxcloud.cloud.api.instance.proxy

import net.voxelpi.voxcloud.cloud.api.instance.CloudInstance
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform

/**
 * A proxy of the cloud.
 */
public interface CloudProxy : CloudInstance {

    /**
     * The port of the proxy.
     */
    public val port: Int

    override val platform: InstancePlatform.Proxy
}
