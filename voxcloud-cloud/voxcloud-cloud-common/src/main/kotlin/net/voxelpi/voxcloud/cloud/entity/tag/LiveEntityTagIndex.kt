package net.voxelpi.voxcloud.cloud.entity.tag

import net.kyori.adventure.key.Key
import net.voxelpi.event.EventScope
import net.voxelpi.event.EventScopeProvider
import net.voxelpi.event.eventScope
import net.voxelpi.event.post
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.cache.CloudCache
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityCategory
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityTagIndexSubscription
import net.voxelpi.voxcloud.cloud.api.entity.event.TagIndexEvents
import net.voxelpi.voxcloud.cloud.api.entity.tag.TagIndex
import net.voxelpi.voxcloud.cloud.api.entity.tag.state.TagIndexSnapshot
import net.voxelpi.voxcloud.cloud.entity.CloudEntityServiceImpl
import net.voxelpi.voxcloud.cloud.link.protocol.cloudbound.entity.tag.CloudBoundEntityTagSetAddTagsPacket
import net.voxelpi.voxcloud.cloud.link.protocol.cloudbound.entity.tag.CloudBoundEntityTagSetRemoveTagsPacket
import net.voxelpi.voxcloud.cloud.util.VoxCloudImplConstants
import org.jetbrains.annotations.ApiStatus

class LiveEntityTagIndex private constructor(
    private val instanceService: CloudEntityServiceImpl,
    cache: CloudCache,
    category: CloudEntityCategory.Identified,
    tag: Key,
    initial: TagIndexSnapshot,
) : AbstractEntityTagIndex(cache, category, tag), TagIndex, EventScopeProvider {

    var active: Boolean = true
        private set

    private var subscriptions: Int = 0

    override val eventScope: EventScope = eventScope()

    private val liveState: MutableSet<CloudId> = initial.state.toMutableSet()
    private var liveVersion: Long = initial.version

    override val size: Int
        get() = liveState.size

    override fun contains(cloudId: CloudId): Boolean {
        return cloudId in liveState
    }

    override fun entries(): Set<CloudId> {
        return liveState.toSet()
    }

    fun createSubscription(): Result<Subscription> = runCatching {
        check(active) { "Creating subscription from inactive tag index" }
        subscriptions += 1
        Subscription(this)
    }

    @ApiStatus.Internal
    fun handleCancelSubscription() {
        // Ignore if the entity is no longer live.
        if (!active) {
            return
        }

        subscriptions -= 1
        if (subscriptions <= 0) {
            active = false
            instanceService.handleStopTrackingTagIndex(this)
        }
    }

    suspend fun refreshFromCache(): Result<Unit> = runCatching {
        var previousVersion: Long
        var version = queryVersion()
        var entries: Set<CloudId>

        var i = 0
        while (true) {
            previousVersion = version
            entries = queryEntries()
            version = queryVersion()
            if (version == previousVersion) {
                break
            }

            i += 1
            if (i >= VoxCloudImplConstants.MAX_CACHE_WRITE_TRIES) {
                throw IllegalStateException("Too many updates for cache refresh of ${category.id} tag $tag tag index. (Failed after $i tries)")
            }
        }

        liveState.clear()
        liveState.addAll(entries)
        liveVersion = version

        // Post an event for the node.
        eventScope.post(TagIndexEvents.UpdateEntities(tag, liveState))
    }

    fun handleEntityCreation(entity: CloudId) {
        val change = liveState.add(entity)
        liveVersion += 1

        // Post an event for the node.
        // Only do this if there was a change to the local state as the (local) events only reflect the local state.
        if (change) {
            eventScope.post(TagIndexEvents.AddEntity(tag, entity))
        }
    }

    fun handleEntityDestruction(entity: CloudId) {
        // Skip if entity was not in set.
        if (entity !in liveState) {
            return
        }

        // Remove entity from set.
        val change = liveState.remove(entity)
        liveVersion += 1

        // Post an event for the node.
        // Only do this if there was a change to the local state as the (local) events only reflect the local state.
        if (change) {
            eventScope.post(TagIndexEvents.RemoveEntity(tag, entity))
        }
    }

    fun handlePacket(packet: CloudBoundEntityTagSetAddTagsPacket) {
        if (tag in packet.addedTags) {
            val change = liveState.add(packet.id)
            liveVersion += 1

            // Post an event for the node.
            // Only do this if there was a change to the local state as the (local) events only reflect the local state.
            if (change) {
                eventScope.post(TagIndexEvents.AddEntity(tag, packet.id))
            }
        }
    }

    fun handlePacket(packet: CloudBoundEntityTagSetRemoveTagsPacket) {
        if (tag in packet.removedTags) {
            val change = liveState.remove(packet.id)
            liveVersion += 1

            // Post an event for the node.
            // Only do this if there was a change to the local state as the (local) events only reflect the local state.
            if (change) {
                eventScope.post(TagIndexEvents.RemoveEntity(tag, packet.id))
            }
        }
    }

    class Subscription(
        private val tagIndex: LiveEntityTagIndex,
    ) : CloudEntityTagIndexSubscription, TagIndex {

        private var subscriptionActive: Boolean = true

        override val active: Boolean
            get() = subscriptionActive && tagIndex.active

        override val eventScope: EventScope = tagIndex.eventScope.createSubScope()

        override fun close() {
            // Do nothing if the subscription has already been canceled.
            if (!active) {
                return
            }

            // Cancel the subscription.
            subscriptionActive = false
            tagIndex.eventScope.unregister(eventScope)
            tagIndex.handleCancelSubscription()
        }

        override val tag: Key
            get() = tagIndex.tag

        override val size: Int
            get() = tagIndex.size

        override fun contains(cloudId: CloudId): Boolean {
            return tagIndex.contains(cloudId)
        }

        override fun entries(): Set<CloudId> {
            return tagIndex.entries()
        }
    }

    companion object {

        /**
         * Loads an existing tag index.
         */
        suspend fun load(
            instanceService: CloudEntityServiceImpl,
            cache: CloudCache,
            category: CloudEntityCategory.Identified,
            tag: Key,
        ): Result<LiveEntityTagIndex> = runCatching {
            val index = LiveEntityTagIndex(instanceService, cache, category, tag, TagIndexSnapshot(emptySet(), -1))
            index.refreshFromCache().getOrThrow()
            index
        }
    }
}
