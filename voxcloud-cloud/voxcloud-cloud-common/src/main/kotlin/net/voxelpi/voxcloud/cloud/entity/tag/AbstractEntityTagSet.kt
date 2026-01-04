package net.voxelpi.voxcloud.cloud.entity.tag

import io.lettuce.core.api.coroutines
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.toSet
import kotlinx.coroutines.future.await
import kotlinx.coroutines.launch
import net.kyori.adventure.key.Key
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.cache.CloudCache
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityCategory
import net.voxelpi.voxcloud.cloud.api.entity.tag.state.MutableTagSetState
import net.voxelpi.voxcloud.cloud.api.entity.tag.state.TagSetState
import net.voxelpi.voxcloud.cloud.api.link.CloudLink
import net.voxelpi.voxcloud.cloud.entity.CloudEntityServiceImpl
import net.voxelpi.voxcloud.cloud.link.protocol.cloudbound.entity.tag.CloudBoundEntityTagSetAddTagsPacket
import net.voxelpi.voxcloud.cloud.link.protocol.cloudbound.entity.tag.CloudBoundEntityTagSetRemoveTagsPacket

abstract class AbstractEntityTagSet(
    protected val cache: CloudCache,
    protected val link: CloudLink,
    protected val entityService: CloudEntityServiceImpl,
    val category: CloudEntityCategory,
    val id: CloudId,
) {
    val setKey: String = tagSetKey(category, id)

    val usesIndices: Boolean
        get() = category is CloudEntityCategory.Identified

    protected suspend fun queryVersion(): Long {
        return cache.connection.coroutines().get("$setKey:version")?.toLong() ?: 0
    }

    protected suspend fun querySize(): Int {
        return cache.connection.coroutines().scard("$setKey:entries")?.toInt() ?: 0
    }

    protected suspend fun queryContains(tag: Key): Boolean {
        return cache.connection.coroutines().sismember("$setKey:entries", tag.asString()) == true
    }

    protected suspend fun loadState(): TagSetState {
        return MutableTagSetState(
            cache.connection.coroutines().smembers("$setKey:entries")
                .filter(Key::parseable)
                .map(Key::key).toSet()
                .toMutableSet()
        )
    }

    /**
     * Inform all network nodes (including this node) about added tags.
     * This includes this node, to allow live tag indices to be updated.
     * However, events for the tag set modification must still be generated in the live entity itself.
     */
    protected fun linkAddTagsToSet(tags: Set<Key>, newVersion: Long) {
        val packet = CloudBoundEntityTagSetAddTagsPacket(category.id, id, tags, newVersion)
        entityService.handleLocalLiveEntityTagAdditions(category, packet)
        link.sendPacketToCloud(packet)
    }

    /**
     * Inform all network nodes (including this node) about removed tags.
     * This includes this node, to allow live tag indices to be updated.
     * However, events for the tag set modification must still be generated in the live entity itself.
     */
    protected fun linkRemoveTagsFromSet(tags: Set<Key>, newVersion: Long) {
        val packet = CloudBoundEntityTagSetRemoveTagsPacket(category.id, id, tags, newVersion)
        entityService.handleLocalLiveEntityTagRemovals(category, packet)
        link.sendPacketToCloud(packet)
    }

    /**
     * Adds the given [tag] to the cache data of this tag set.
     */
    protected suspend fun cacheAddTagToSet(tag: Key): Pair<Boolean, Long> {
        // Modify cache data.
        val changed = (cache.connection.coroutines().sadd("$setKey:entries", tag.asString()) ?: 0L) != 0L
        val version = cache.connection.coroutines().incr("$setKey:version")!!

        // Update relevant tag indices.
        if (usesIndices) {
            cacheAddSetToTagIndex(tag)
        }

        return Pair(changed, version)
    }

    /**
     * Removes the given [tag] from the cache data of this tag set.
     */
    protected suspend fun cacheRemoveTagFromSet(tag: Key): Pair<Boolean, Long> {
        // Modify cache data.
        val changed = (cache.connection.coroutines().srem("$setKey:entries", tag.asString()) ?: 0L) != 0L
        val version = cache.connection.coroutines().incr("$setKey:version")!!

        // Update relevant tag indices.
        if (usesIndices) {
            cacheRemoveSetFromTagIndex(tag)
        }

        return Pair(changed, version)
    }

    /**
     * Adds the given [tags] to the cache data of this tag set.
     */
    protected suspend fun cacheAddTagsToSet(tags: Set<Key>): Pair<Int, Long> {
        // Modify cache data.
        val changed = cache.connection.coroutines().sadd("$setKey:entries", *tags.map(Key::asString).toTypedArray())?.toInt() ?: 0
        val version = cache.connection.coroutines().incr("$setKey:version")!!

        // Update relevant tag indices.
        if (usesIndices) {
            cacheAddSetToTagIndices(tags)
        }

        return Pair(changed, version)
    }

    /**
     * Removes the given [tags] from the cache data of this tag set.
     */
    protected open suspend fun cacheRemoveTagsFromSet(tags: Set<Key>): Pair<Int, Long> {
        // Modify cache data.
        val changed = cache.connection.coroutines().srem("$setKey:entries", *tags.map(Key::asString).toTypedArray())?.toInt() ?: 0
        val version = cache.connection.coroutines().incr("$setKey:version")!!

        // Update relevant tag indices.
        if (usesIndices) {
            cacheRemoveSetFromTagIndices(tags)
        }

        return Pair(changed, version)
    }

    /**
     * Clears the cache data of this tag set.
     */
    protected open suspend fun cacheClearSet(): Pair<Set<Key>, Long> {
        // Modify cache data.
        val result = cache.connection.coroutines().spop("$setKey:entries", Long.MAX_VALUE)
            .filter(Key::parseable)
            .map(Key::key)
            .toSet()
        val version = cache.connection.coroutines().incr("$setKey:version")!!

        // Update relevant tag indices.
        if (usesIndices) {
            cacheRemoveSetFromTagIndices(result)
        }

        return Pair(result, version)
    }

    /**
     * Adds the id of this tag set to the cache data of the index of the given [tag].
     */
    private suspend fun cacheAddSetToTagIndex(tag: Key) {
        val indexKey = tagIndexKey(category, tag)
        cache.connection.coroutines().sadd("$indexKey:index", id.qualifier)
        cache.connection.coroutines().incr("$indexKey:version")
    }

    /**
     * Removes the id of this tag set from the cache data of the index of the given [tag].
     */
    private suspend fun cacheRemoveSetFromTagIndex(tag: Key) {
        val indexKey = tagIndexKey(category, tag)
        cache.connection.coroutines().srem("$indexKey:index", id.qualifier)
        cache.connection.coroutines().incr("$indexKey:version")
    }

    /**
     * Adds the id of this tag set to the cache data of the indices of the given [tags].
     */
    private suspend fun cacheAddSetToTagIndices(tags: Collection<Key>) {
        // Add the object id to the tag indices.
        val commands = cache.connection.async()
        coroutineScope {
            for (tag in tags) {
                launch {
                    val indexKey = tagIndexKey(category, tag)
                    commands.sadd("$indexKey:index", id.qualifier).await()
                    commands.incr("$indexKey:version").await()
                }
            }
        }
    }

    /**
     * Removes the id of this tag set from the cache data of the indices of the given [tags].
     */
    private suspend fun cacheRemoveSetFromTagIndices(tags: Collection<Key>) {
        // Remove the object id from the tag indices.
        val commands = cache.connection.async()
        coroutineScope {
            for (tag in tags) {
                launch {
                    val indexKey = tagIndexKey(category, tag)
                    commands.srem("$indexKey:index", id.qualifier).await()
                    commands.incr("$indexKey:version").await()
                }
            }
        }
    }

    companion object {

        fun tagSetKey(category: CloudEntityCategory, id: CloudId): String {
            return when (category) {
                is CloudEntityCategory.Identified -> "${category.id}:${id.uniqueId}:tags"
                is CloudEntityCategory.Singleton -> "${category.id}:tags"
            }
        }

        fun tagIndexKey(category: CloudEntityCategory, tag: Key): String {
            return when (category) {
                is CloudEntityCategory.Identified -> "tags:${category.id}:$tag"
                is CloudEntityCategory.Singleton -> "tags:${category.id}:$tag"
            }
        }
    }
}
