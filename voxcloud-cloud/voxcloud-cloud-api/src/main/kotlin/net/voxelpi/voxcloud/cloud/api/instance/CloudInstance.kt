package net.voxelpi.voxcloud.cloud.api.instance

import net.voxelpi.voxcloud.cloud.api.CloudId

/**
 * An instance of the cloud.
 */
public interface CloudInstance {

    /**
     * The id of the instance.
     */
    public val id: CloudId

    /**
     * The name of the instance.
     */
    public val name: String
        get() = id.name

    /**
     * The platform of the instance.
     */
    public val platform: InstancePlatform
}
