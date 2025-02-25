package net.voxelpi.voxcloud.cloud.api.user.data

import net.voxelpi.mclib.api.profile.MinecraftProfile
import net.voxelpi.mclib.api.profile.MinecraftProfileSnapshot
import net.voxelpi.voxcloud.cloud.api.storage.property.state.MutablePropertyMapState
import net.voxelpi.voxcloud.cloud.api.storage.property.state.PropertyMapState
import net.voxelpi.voxcloud.cloud.api.storage.tag.state.MutableTagSetState
import net.voxelpi.voxcloud.cloud.api.storage.tag.state.TagSetState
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
     * Properties of the user.
     */
    public val properties: PropertyMapState

    /**
     * Tags of the user.
     */
    public val tags: TagSetState

    /**
     * Creates a mutable copy of this user data.
     */
    public fun mutableCopy(): MutableCloudUserData

    /**
     * Creates a modified copy of this user data.
     */
    public fun modify(block: MutableCloudUserData.() -> Unit): CloudUserData

    public companion object {

        /**
         * Creates the user data for a new user.
         */
        public fun createNewUser(profileSnapshot: MinecraftProfileSnapshot): CloudUserData {
            return MutableCloudUserData(profileSnapshot, MutablePropertyMapState(), MutableTagSetState())
        }
    }
}
