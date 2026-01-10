package net.voxelpi.voxcloud.cloud.api.user.state

import net.voxelpi.mclib.api.profile.MinecraftIdentity
import net.voxelpi.mclib.api.profile.MinecraftProfile
import net.voxelpi.mclib.api.profile.MinecraftProfileSnapshot
import net.voxelpi.voxcloud.cloud.api.entity.property.state.MutablePropertyMapState
import net.voxelpi.voxcloud.cloud.api.entity.state.MutableCloudEntityState
import net.voxelpi.voxcloud.cloud.api.entity.tag.state.MutableTagSetState

public data class MutableCloudUserState(
    override val entity: MutableCloudEntityState,
    val minecraftProfileSnapshot: MinecraftProfileSnapshot,
) : CloudUserState {

    override val minecraftIdentity: MinecraftIdentity
        get() = MinecraftIdentity(entity.id.uniqueId, entity.id.name)

    override fun minecraftProfileSnapshot(): MinecraftProfileSnapshot {
        return minecraftProfileSnapshot
    }

    override val properties: MutablePropertyMapState
        get() = entity.properties

    override val tags: MutableTagSetState
        get() = entity.tags

    override val minecraftProfile: MinecraftProfile
        get() = minecraftProfileSnapshot.profile

    override fun mutableCopy(): MutableCloudUserState {
        return copy()
    }

    override fun modify(block: MutableCloudUserState.() -> Unit): CloudUserState {
        val copy = copy()
        copy.block()
        return copy
    }

    override fun userState(): CloudUserState {
        return mutableCopy()
    }
}
