package net.voxelpi.voxcloud.cloud.api.user.data

import net.kyori.adventure.key.Key
import net.voxelpi.mclib.api.profile.MinecraftProfile
import net.voxelpi.mclib.api.profile.MinecraftProfileSnapshot
import java.util.UUID

/**
 * The data of a cloud user.
 */
public interface CloudUserData {

    /**
     * The unique id of the user.
     */
    public val uniqueId: UUID
        get() = minecraftProfileSnapshot.profile.uniqueId

    /**
     * The profile snapshot of the user.
     */
    public val minecraftProfileSnapshot: MinecraftProfileSnapshot

    /**
     * The profile of the user.
     */
    public val minecraftProfile: MinecraftProfile
        get() = minecraftProfileSnapshot.profile

    /**
     * Persistent properties of the user.
     */
    public val persistentProperties: Map<Key, String>

    /**
     * Creates a mutable copy of this user data.
     */
    public fun mutableCopy(): MutableCloudUserData

    /**
     * Creates a modified copy of this user data.
     */
    public fun modify(block: MutableCloudUserData.() -> Unit): CloudUserData
}
