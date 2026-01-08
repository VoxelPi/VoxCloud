package net.voxelpi.voxcloud.cloud.api.user

import net.kyori.adventure.identity.Identified
import net.kyori.adventure.identity.Identity
import net.voxelpi.mclib.api.profile.MinecraftIdentity
import net.voxelpi.mclib.api.profile.MinecraftProfile
import net.voxelpi.mclib.api.profile.MinecraftProfileSnapshot
import net.voxelpi.voxcloud.cloud.api.NodeCloudBridge
import net.voxelpi.voxcloud.cloud.api.entity.wrapper.AsyncCloudEntityViewWrapper
import net.voxelpi.voxcloud.cloud.api.user.state.CloudUserState

public interface AsyncCloudUserView : Identified, AsyncCloudEntityViewWrapper {

    /**
     * The [MinecraftIdentity] of the player.
     */
    public val minecraftIdentity: MinecraftIdentity

    /**
     * The [MinecraftProfile] of the user.
     */
    public suspend fun minecraftProfile(): MinecraftProfile

    /**
     * Gets the latest [MinecraftProfileSnapshot] of the user.
     */
    public suspend fun minecraftProfileSnapshot(): MinecraftProfileSnapshot

    /**
     * Gets the [CloudUserState] of the user.
     */
    public suspend fun userState(): CloudUserState

    override fun identity(): Identity {
        return Identity.identity(uniqueId)
    }

    /**
     * Checks if the given user is online.
     */
    public fun isOnline(): Boolean {
        return NodeCloudBridge.cloud.playerService.isOnline(this)
    }
}
