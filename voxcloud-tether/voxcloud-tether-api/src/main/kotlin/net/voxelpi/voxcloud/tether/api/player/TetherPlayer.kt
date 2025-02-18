package net.voxelpi.voxcloud.tether.api.player

import net.voxelpi.voxcloud.cloud.api.player.CloudPlayer
import net.voxelpi.voxcloud.cloud.api.storage.property.PropertyMap
import net.voxelpi.voxcloud.cloud.api.storage.tag.TagSet

public interface TetherPlayer : CloudPlayer {

    /**
     * The properties of the player.
     */
    public val properties: PropertyMap

    /**
     * The tags of the player.
     */
    public val tags: TagSet
}
