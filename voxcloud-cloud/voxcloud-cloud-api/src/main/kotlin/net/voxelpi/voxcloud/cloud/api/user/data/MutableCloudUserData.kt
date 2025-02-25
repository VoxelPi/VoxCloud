package net.voxelpi.voxcloud.cloud.api.user.data

import net.voxelpi.mclib.api.profile.MinecraftProfileSnapshot
import net.voxelpi.voxcloud.cloud.api.storage.property.state.MutablePropertyMapState
import net.voxelpi.voxcloud.cloud.api.storage.tag.state.MutableTagSetState

public data class MutableCloudUserData(
    override val minecraftProfileSnapshot: MinecraftProfileSnapshot,
    override val properties: MutablePropertyMapState,
    override val tags: MutableTagSetState,
) : CloudUserData {

    override fun mutableCopy(): MutableCloudUserData {
        return copy()
    }

    override fun modify(block: MutableCloudUserData.() -> Unit): CloudUserData {
        val copy = copy()
        copy.block()
        return copy
    }
}
