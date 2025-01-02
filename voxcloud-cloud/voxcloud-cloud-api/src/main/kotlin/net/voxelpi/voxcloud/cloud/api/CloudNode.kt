package net.voxelpi.voxcloud.cloud.api

import net.voxelpi.voxcloud.cloud.api.link.CloudLink

/**
 * A node that is connected to the cloud.
 */
public interface CloudNode {

    /**
     * The cloud id of the node.
     */
    public val id: CloudId

    /**
     * The name of the node.
     */
    public val name: String
        get() = id.name

    /**
     * The link of the cloud.
     */
    public val cloudLink: CloudLink

    /**
     * The vault of the cloud.
     */
    public val cloudVault: CloudVault
}
