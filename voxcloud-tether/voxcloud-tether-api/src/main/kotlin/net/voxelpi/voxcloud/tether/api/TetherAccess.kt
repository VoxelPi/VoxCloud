package net.voxelpi.voxcloud.tether.api

import net.voxelpi.voxcloud.cloud.api.NodeAccess

public interface TetherAccess : NodeAccess {

    /**
     * The instance of this tether.
     */
    public val instance: InstanceContext
}
