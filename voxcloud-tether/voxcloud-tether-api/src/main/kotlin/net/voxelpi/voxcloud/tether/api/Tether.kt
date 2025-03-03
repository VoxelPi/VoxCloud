package net.voxelpi.voxcloud.tether.api

import net.voxelpi.voxcloud.cloud.api.CloudNode
import net.voxelpi.voxcloud.cloud.api.instance.CloudInstance

public interface Tether : CloudNode {

    /**
     * The instance of this tether.
     */
    public val instance: CloudInstance

    public companion object {

        /**
         * Returns the current VoxCloud tether instance.
         */
        public fun get(): Tether {
            return TetherCloudProvider.tether
        }
    }
}
