package net.voxelpi.voxcloud.server.paper.util

/**
 * Calculates the entity event id for the given permission level [level].
 * For more information see: https://minecraft.wiki/w/Minecraft_Wiki:Projects/wiki.vg_merge/Entity_statuses#Player.
 */
fun entityEventFromPermissionLevel(level: Int): Byte {
    return (level + 24).toByte()
}
