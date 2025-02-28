package net.voxelpi.voxcloud.cloud.api.storage.tag

import net.kyori.adventure.key.Key
import net.voxelpi.voxcloud.cloud.api.CloudId

public interface AsyncTag {

    public val id: Key

    public suspend fun entries(): Set<CloudId>

    public suspend fun size(): Int

    public suspend operator fun contains(cloudId: CloudId): Boolean
}
