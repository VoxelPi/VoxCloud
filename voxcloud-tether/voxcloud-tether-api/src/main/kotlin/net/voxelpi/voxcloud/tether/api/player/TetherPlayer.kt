package net.voxelpi.voxcloud.tether.api.player

import net.voxelpi.voxcloud.cloud.api.player.CloudPlayer
import net.voxelpi.voxcloud.cloud.api.storage.property.MutablePropertyMap

public interface TetherPlayer : CloudPlayer {

    /**
     * The properties of the player.
     */
    public val properties: MutablePropertyMap
}
