package net.voxelpi.voxcloud.cloud.api.user.state

import net.voxelpi.mclib.api.profile.MinecraftProfileSnapshot
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityCategories
import net.voxelpi.voxcloud.cloud.api.entity.property.state.PropertyMapState
import net.voxelpi.voxcloud.cloud.api.entity.state.CloudEntityState
import net.voxelpi.voxcloud.cloud.api.entity.state.MutableCloudEntityState
import net.voxelpi.voxcloud.cloud.api.entity.tag.state.TagSetState
import net.voxelpi.voxcloud.cloud.api.entity.wrapper.CloudEntityViewWrapper
import net.voxelpi.voxcloud.cloud.api.user.CloudUserView

/**
 * The data of a cloud user.
 */
public interface CloudUserState : CloudEntityViewWrapper, CloudUserView {

    /**
     * The entity state of the user.
     */
    override val entity: CloudEntityState

    /**
     * Properties of the user.
     */
    override val properties: PropertyMapState

    /**
     * Tags of the user.
     */
    override val tags: TagSetState

    /**
     * Creates a mutable copy of this user data.
     */
    public fun mutableCopy(): MutableCloudUserState

    /**
     * Creates a modified copy of this user data.
     */
    public fun modify(block: MutableCloudUserState.() -> Unit): CloudUserState

    public companion object {

        /**
         * Creates the user data for a new user.
         */
        public fun createNewUser(profileSnapshot: MinecraftProfileSnapshot): CloudUserState {
            val id = CloudId.Simple(profileSnapshot.profile.uniqueId, profileSnapshot.profile.username)
            val entityState = MutableCloudEntityState(id, CloudEntityCategories.PLAYER)
            return MutableCloudUserState(entityState, profileSnapshot)
        }
    }
}
