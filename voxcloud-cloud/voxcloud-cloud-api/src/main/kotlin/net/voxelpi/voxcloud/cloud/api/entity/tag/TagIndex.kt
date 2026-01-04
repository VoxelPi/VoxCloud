package net.voxelpi.voxcloud.cloud.api.entity.tag

import net.kyori.adventure.key.Key
import net.voxelpi.voxcloud.cloud.api.CloudId

public interface TagIndex {

    /**
     * The tag.
     */
    public val tag: Key

    /**
     * The ids of all sets that have this tag.
     */
    public fun entries(): Set<CloudId>

    /**
     * The number of entries that have this tag.
     */
    public val size: Int

    /**
     * If the tag contains a given [cloudId].
     */
    public operator fun contains(cloudId: CloudId): Boolean

    /**
     * Returns an async api instance of this tag set.
     */
    public fun async(): AsyncTagIndex {
        return AsyncAdapter(this)
    }

    private class AsyncAdapter(
        val tagIndex: TagIndex,
    ) : AsyncTagIndex {

        override val tag: Key
            get() = tagIndex.tag

        override suspend fun entries(): Set<CloudId> {
            return tagIndex.entries()
        }

        override suspend fun size(): Int {
            return tagIndex.size
        }

        override suspend fun contains(cloudId: CloudId): Boolean {
            return cloudId in tagIndex
        }
    }
}
