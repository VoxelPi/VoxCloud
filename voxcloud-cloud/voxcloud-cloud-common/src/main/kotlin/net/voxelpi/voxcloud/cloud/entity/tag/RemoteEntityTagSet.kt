package net.voxelpi.voxcloud.cloud.entity.tag

import net.kyori.adventure.key.Key
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.cache.CloudCache
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityCategory
import net.voxelpi.voxcloud.cloud.api.entity.tag.AsyncTagSet
import net.voxelpi.voxcloud.cloud.api.entity.tag.state.TagSetState
import net.voxelpi.voxcloud.cloud.api.link.CloudLink
import net.voxelpi.voxcloud.cloud.entity.CloudEntityServiceImpl

class RemoteEntityTagSet(
    cache: CloudCache,
    link: CloudLink,
    entityService: CloudEntityServiceImpl,
    category: CloudEntityCategory,
    id: CloudId,
) : AbstractEntityTagSet(cache, link, entityService, category, id), AsyncTagSet {

    suspend fun version(): Long {
        return queryVersion()
    }

    override suspend fun size(): Int {
        return querySize()
    }

    override suspend fun contains(tag: Key): Boolean {
        return queryContains(tag)
    }

    override suspend fun state(): TagSetState {
        return loadState()
    }

    override suspend fun add(tag: Key): Boolean {
        val (result, newVersion) = cacheAddTagToSet(tag)
        linkAddTagsToSet(setOf(tag), newVersion)
        return result
    }

    override suspend fun remove(tag: Key): Boolean {
        val (result, newVersion) = cacheRemoveTagFromSet(tag)
        linkRemoveTagsFromSet(setOf(tag), newVersion)
        return result
    }

    override suspend fun addAll(tags: Collection<Key>): Int {
        val tags = tags.toSet()
        val (result, newVersion) = cacheAddTagsToSet(tags)
        linkAddTagsToSet(tags, newVersion)
        return result
    }

    override suspend fun removeAll(tags: Collection<Key>): Int {
        val tags = tags.toSet()
        val (result, newVersion) = cacheRemoveTagsFromSet(tags)
        linkRemoveTagsFromSet(tags, newVersion)
        return result
    }

    override suspend fun clear(): Set<Key> {
        val (removed, newVersion) = cacheClearSet()
        linkRemoveTagsFromSet(removed, newVersion)
        return removed
    }
}
