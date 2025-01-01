package net.voxelpi.voxcloud.cloud.api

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
}
