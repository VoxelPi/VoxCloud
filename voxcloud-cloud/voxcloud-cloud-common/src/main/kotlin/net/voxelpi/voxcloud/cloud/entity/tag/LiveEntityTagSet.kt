package net.voxelpi.voxcloud.cloud.entity.tag

import io.lettuce.core.api.coroutines
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.future.await
import kotlinx.coroutines.launch
import net.kyori.adventure.key.Key
import net.voxelpi.event.post
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.cache.CloudCache
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityCategory
import net.voxelpi.voxcloud.cloud.api.entity.event.CloudEntityStateEvents
import net.voxelpi.voxcloud.cloud.api.entity.tag.TagSet
import net.voxelpi.voxcloud.cloud.api.entity.tag.state.MutableTagSetState
import net.voxelpi.voxcloud.cloud.api.entity.tag.state.TagSetSnapshot
import net.voxelpi.voxcloud.cloud.api.entity.tag.state.TagSetState
import net.voxelpi.voxcloud.cloud.api.link.CloudLink
import net.voxelpi.voxcloud.cloud.entity.CloudEntityServiceImpl
import net.voxelpi.voxcloud.cloud.entity.LiveCloudEntity
import net.voxelpi.voxcloud.cloud.link.protocol.cloudbound.entity.tag.CloudBoundEntityTagSetAddTagsPacket
import net.voxelpi.voxcloud.cloud.link.protocol.cloudbound.entity.tag.CloudBoundEntityTagSetRemoveTagsPacket
import net.voxelpi.voxcloud.cloud.util.VoxCloudImplConstants

class LiveEntityTagSet private constructor(
    cache: CloudCache,
    link: CloudLink,
    entityService: CloudEntityServiceImpl,
    category: CloudEntityCategory,
    id: CloudId,
    initial: TagSetSnapshot,
) : AbstractEntityTagSet(cache, link, entityService, category, id), TagSet {

    lateinit var entity: LiveCloudEntity
    private val liveState: MutableTagSetState = initial.state.mutableCopy()
    private var liveVersion: Long = initial.version

    override val size: Int
        get() = liveState.size

    override fun contains(tag: Key): Boolean {
        return tag in liveState
    }

    override fun containsAll(tags: Collection<Key>): Boolean {
        return liveState.containsAll(tags)
    }

    override fun state(): TagSetState {
        return liveState.mutableCopy()
    }

    override suspend fun add(tag: Key): Boolean {
        val before = liveState.mutableCopy()

        // Modify cache data.
        val (changed, newVersion) = cacheAddTagToSet(tag)

        // Modify live data.
        liveVersion = newVersion
        liveState.add(tag)

        // Send event to node.
        entity.eventScope.post(CloudEntityStateEvents.TagSetUpdate(entity, before, liveState.mutableCopy()))

        // Send event to cloud.
        linkAddTagsToSet(setOf(tag), newVersion)

        return changed
    }

    override suspend fun remove(tag: Key): Boolean {
        val before = liveState.mutableCopy()

        // Modify cache data.
        val (changed, newVersion) = cacheRemoveTagFromSet(tag)

        // Modify live data.
        liveVersion = newVersion
        liveState.remove(tag)

        // Send event to node.
        entity.eventScope.post(CloudEntityStateEvents.TagSetUpdate(entity, before, liveState.mutableCopy()))

        // Send event to cloud.
        linkRemoveTagsFromSet(setOf(tag), newVersion)
        return changed
    }

    override suspend fun addAll(tags: Collection<Key>): Int {
        val before = liveState.mutableCopy()
        val tags = tags.toSet()

        // Modify cache data.
        val (changed, newVersion) = cacheAddTagsToSet(tags)

        // Modify live data.
        liveVersion = newVersion
        liveState.addAll(tags)

        // Send event to node.
        entity.eventScope.post(CloudEntityStateEvents.TagSetUpdate(entity, before, liveState.mutableCopy()))

        // Send event to cloud.
        linkAddTagsToSet(tags, newVersion)
        return changed
    }

    override suspend fun removeAll(tags: Collection<Key>): Int {
        val before = liveState.mutableCopy()
        val tags = tags.toSet()

        // Modify cache data.
        val (changed, newVersion) = cacheRemoveTagsFromSet(tags)

        // Modify live data.
        liveVersion = newVersion
        liveState.removeAll(tags)

        // Send event to node.
        entity.eventScope.post(CloudEntityStateEvents.TagSetUpdate(entity, before, liveState.mutableCopy()))

        // Send event to cloud.
        linkRemoveTagsFromSet(tags, newVersion)
        return changed
    }

    override suspend fun clear(): Set<Key> {
        val before = liveState.mutableCopy()

        // Modify cache data.
        val (removed, newVersion) = cacheClearSet()

        // Modify live data.
        liveVersion = newVersion
        liveState.clear()

        // Send event to node.
        entity.eventScope.post(CloudEntityStateEvents.TagSetUpdate(entity, before, liveState.mutableCopy()))

        // Send event to cloud.
        linkRemoveTagsFromSet(removed, newVersion)
        return removed
    }

    suspend fun refreshFromCache(): Result<Unit> = runCatching {
        val before = liveState.mutableCopy()

        var previousVersion: Long
        var version = queryVersion()
        var entries: Set<Key>

        var i = 0
        while (true) {
            previousVersion = version
            entries = loadState().data
            version = queryVersion()
            if (version == previousVersion) {
                break
            }

            i += 1
            if (i >= VoxCloudImplConstants.MAX_CACHE_WRITE_TRIES) {
                throw IllegalStateException("Too many updates for cache refresh of ${category.id} entity $id tag set. (Failed after $i tries)")
            }
        }

        // Modify live data.
        liveState.data.clear()
        liveState.data.addAll(entries)
        liveVersion = version

        // Send event to node.
        entity.eventScope.post(CloudEntityStateEvents.TagSetUpdate(entity, before, liveState.mutableCopy()))
    }

    suspend fun handlePacket(packet: CloudBoundEntityTagSetAddTagsPacket) {
        if (packet.version == liveVersion + 1) {
            liveState.addAll(packet.addedTags)
            liveVersion = packet.version
        } else {
            refreshFromCache()
        }
    }

    suspend fun handlePacket(packet: CloudBoundEntityTagSetRemoveTagsPacket) {
        if (packet.version == liveVersion + 1) {
            liveState.removeAll(packet.removedTags)
            liveVersion = packet.version
        } else {
            refreshFromCache()
        }
    }

    companion object {

        /**
         * Creates a new tag set and initializes with the provided [initialState].
         * Returns a failure if tag set already exists for an entity with the given [id] in the given [category].
         */
        suspend fun create(
            cache: CloudCache,
            link: CloudLink,
            entityService: CloudEntityServiceImpl,
            category: CloudEntityCategory,
            id: CloudId,
            initialState: TagSetState,
        ): Result<LiveEntityTagSet> = runCatching {
            val commands = cache.connection.coroutines()
            val setKey = tagSetKey(category, id)

            // Check if a tag set already exists for that entity.
            if ((commands.exists("$setKey:version") ?: 0L) != 0L) {
                throw IllegalStateException("A property map already exists for the entity $id of category ${category.id}")
            }

            // Write data to cache.
            commands.sadd("$setKey:entries", *initialState.data.map(Key::asString).toTypedArray())
            commands.set("$setKey:version", "0")
            if (category is CloudEntityCategory.Identified) {
                // Add entity id to all tag indices.
                val commands = cache.connection.async()
                coroutineScope {
                    for (tag in initialState.data) {
                        launch {
                            val indexKey = tagIndexKey(category, tag)
                            commands.sadd("$indexKey:index", id.qualifier).await()
                            commands.incr("$indexKey:version").await()
                        }
                    }
                }
            }

            // Create and return the live entity tag set.
            val snapshot = TagSetSnapshot(initialState, 0)
            LiveEntityTagSet(cache, link, entityService, category, id, snapshot)
        }

        /**
         * Loads an existing tag set.
         * The caller needs to call refreshFromCache before using the tag set!
         */
        fun load(
            cache: CloudCache,
            link: CloudLink,
            entityService: CloudEntityServiceImpl,
            category: CloudEntityCategory,
            id: CloudId,
        ): Result<LiveEntityTagSet> = runCatching {
            val snapshot = TagSetSnapshot(MutableTagSetState(), -1)
            LiveEntityTagSet(cache, link, entityService, category, id, snapshot)
        }
    }
}
