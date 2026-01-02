package net.voxelpi.voxcloud.cloud.api.player

import net.kyori.adventure.key.Key

public object PlayerTags {

    /**
     * Tag that indicates if a player is a player.
     * Every player has this tag.
     */
    public val PLAYER: Key = Key.key("voxcloud", "player")
}
