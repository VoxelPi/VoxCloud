package net.voxelpi.voxcloud.cloud.api.user.data

import net.kyori.adventure.key.Key
import net.voxelpi.mclib.api.profile.MinecraftProfileSnapshot

public data class MutableCloudUserData(
    override val minecraftProfileSnapshot: MinecraftProfileSnapshot,
    override val persistentProperties: MutableMap<Key, String>,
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
