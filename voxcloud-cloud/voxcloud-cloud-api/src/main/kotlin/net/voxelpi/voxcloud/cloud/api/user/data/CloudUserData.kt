package net.voxelpi.voxcloud.cloud.api.user.data

import net.voxelpi.mclib.api.profile.MinecraftProfile
import net.voxelpi.mclib.api.profile.MinecraftProfileSnapshot
import java.util.UUID

/**
 * The data of a cloud player.
 */
public interface CloudUserData {

    /**
     * The unique id of the player.
     */
    public val uniqueId: UUID

    /**
     * The profile snapshot of the player.
     */
    public val minecraftProfileSnapshot: MinecraftProfileSnapshot

    /**
     * The profile of the player.
     */
    public val minecraftProfile: MinecraftProfile
        get() = minecraftProfileSnapshot.profile
}
