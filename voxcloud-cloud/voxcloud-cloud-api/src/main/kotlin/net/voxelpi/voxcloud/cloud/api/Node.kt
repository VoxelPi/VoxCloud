package net.voxelpi.voxcloud.cloud.api

/**
 * A node that is connected to the cloud.
 */
public interface Node : NodeAccess {

    /**
     * The id of the node.
     */
    public val id: CloudId
}
