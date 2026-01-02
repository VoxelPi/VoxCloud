package net.voxelpi.voxcloud.cloud.api.entity.tag

import net.kyori.adventure.key.Key
import net.voxelpi.voxcloud.cloud.api.CloudId

public interface AsyncTagIndex {

    /**
     * The tag.
     */
    public val tag: Key

    /**
     * The ids of all sets that have this tag.
     */
    public suspend fun entries(): Set<CloudId>

    /**
     * The number of entries that have this tag.
     */
    public suspend fun size(): Int

    /**
     * If the tag contains a given [cloudId].
     */
    public suspend operator fun contains(cloudId: CloudId): Boolean
}
