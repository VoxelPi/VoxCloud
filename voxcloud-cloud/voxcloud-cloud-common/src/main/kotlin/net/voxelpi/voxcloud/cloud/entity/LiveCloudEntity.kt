package net.voxelpi.voxcloud.cloud.entity

import io.lettuce.core.api.coroutines
import net.voxelpi.event.EventScope
import net.voxelpi.event.EventScopeProvider
import net.voxelpi.event.eventScope
import net.voxelpi.event.post
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.cache.CloudCache
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntity
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityCategory
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntitySubscription
import net.voxelpi.voxcloud.cloud.api.entity.event.CloudEntityStateEvents
import net.voxelpi.voxcloud.cloud.api.entity.property.state.PropertyMapState
import net.voxelpi.voxcloud.cloud.api.entity.tag.state.TagSetState
import net.voxelpi.voxcloud.cloud.api.entity.wrapper.CloudEntityWrapper
import net.voxelpi.voxcloud.cloud.api.link.CloudLink
import net.voxelpi.voxcloud.cloud.entity.property.LiveEntityPropertyMap
import net.voxelpi.voxcloud.cloud.entity.tag.LiveEntityTagSet
import net.voxelpi.voxcloud.cloud.link.protocol.cloudbound.entity.CloudBoundEntityDestroyPacket
import net.voxelpi.voxcloud.cloud.link.protocol.cloudbound.entity.property.CloudBoundEntityPropertyMapApplyPatchPacket
import net.voxelpi.voxcloud.cloud.link.protocol.cloudbound.entity.tag.CloudBoundEntityTagSetAddTagsPacket
import net.voxelpi.voxcloud.cloud.link.protocol.cloudbound.entity.tag.CloudBoundEntityTagSetRemoveTagsPacket
import org.jetbrains.annotations.ApiStatus

class LiveCloudEntity(
    private val cache: CloudCache,
    private val link: CloudLink,
    private val entityService: CloudEntityServiceImpl,
    override val category: CloudEntityCategory,
    override val id: CloudId,
    override val properties: LiveEntityPropertyMap,
    override val tags: LiveEntityTagSet,
) : CloudEntity, EventScopeProvider {

    var active: Boolean = true
        private set

    private var subscriptions: Int = 0

    override val eventScope: EventScope = eventScope()

    fun createSubscription(): Result<Subscription> = runCatching {
        check(active) { "Creating subscription from inactive entity" }
        subscriptions += 1
        Subscription(this, false)
    }

    fun createWeakSubscription(): Result<Subscription> = runCatching {
        check(active) { "Creating subscription from inactive entity" }
        Subscription(this, true)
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
            entityService.handleStopTrackingEntity(this)
        }
    }

    fun destroy(): Result<Unit> = runCatching {
        if (!active) {
            throw IllegalStateException("Trying to destroying already destroyed ${category.id} entity $id")
        }

        // Deactivate the live entity.
        deactivate()

        // Sending event to this node.
        entityService.handleEntityDestruction(category, id)

        // Send event to cloud.
        link.sendPacketToCloud(CloudBoundEntityDestroyPacket(category.id, id))

        // Remove cache data.
        val cmd = cache.connection.async()
        val key = entityKey(category, id)
        cmd.del("$key:id", "$key:properties:entries", "$key:properties:version", "$key:tags:entries", "$key:tags:version")
        cmd.srem("entities:${category.id}", id.qualifier)
    }

    /**
     * Deactivates the live entity and all it's subscriptions.
     * May be called multiple times.
     */
    fun deactivate() {
        active = false
    }

    suspend fun handlePacket(packet: CloudBoundEntityPropertyMapApplyPatchPacket) {
        val before = properties.state()
        properties.handlePacket(packet)
        val after = properties.state()

        // Fire an event.
        eventScope.post(CloudEntityStateEvents.PropertyMapUpdate(this, before, after))
    }

    suspend fun handlePacket(packet: CloudBoundEntityTagSetAddTagsPacket) {
        val before = tags.state()
        tags.handlePacket(packet)
        val after = tags.state()

        // Fire an event.
        eventScope.post(CloudEntityStateEvents.TagSetUpdate(this, before, after))
    }

    suspend fun handlePacket(packet: CloudBoundEntityTagSetRemoveTagsPacket) {
        val before = tags.state()
        tags.handlePacket(packet)
        val after = tags.state()

        // Fire an event.
        eventScope.post(CloudEntityStateEvents.TagSetUpdate(this, before, after))
    }

    class Subscription(
        override val entity: LiveCloudEntity,
        val weak: Boolean,
    ) : CloudEntitySubscription, CloudEntityWrapper {

        private var subscriptionActive: Boolean = true

        override val active: Boolean
            get() = subscriptionActive && entity.active

        override val eventScope: EventScope = entity.eventScope.createSubScope()

        override fun close() {
            // Do nothing if the subscription has already been canceled.
            if (!active) {
                return
            }

            // Cancel the subscription.
            subscriptionActive = false
            entity.eventScope.unregister(eventScope)
            if (!weak) {
                entity.handleCancelSubscription()
            }
        }

        override suspend fun destroy() {
            entity.destroy()
        }
    }

    companion object {
        fun entityKey(category: CloudEntityCategory, id: CloudId): String {
            return when (category) {
                is CloudEntityCategory.Identified -> "${category.id}:${id.uniqueId}"
                is CloudEntityCategory.Singleton -> category.id
            }
        }

        fun entityKey(category: CloudEntityCategory.Singleton): String {
            return category.id
        }

        /**
         * Creates a new cloud entity and initializes with the provided [initialProperties] & [initialTags].
         * Returns a failure if property map already exists for an entity with the given [id] in the given [category].
         */
        suspend fun create(
            cache: CloudCache,
            link: CloudLink,
            entityService: CloudEntityServiceImpl,
            category: CloudEntityCategory,
            id: CloudId,
            initialProperties: PropertyMapState,
            initialTags: TagSetState,
        ): Result<LiveCloudEntity> = runCatching {
            val commands = cache.connection.coroutines()
            val entityKey = entityKey(category, id)

            // Check if the entity with the given id already exists.
            if ((commands.exists("$entityKey:id") ?: 0L) != 0L) {
                when (category) {
                    is CloudEntityCategory.Identified -> throw IllegalStateException("The ${category.id} cloud entity $id already exists")
                    is CloudEntityCategory.Singleton -> throw IllegalStateException("A ${category.id} singleton cloud entity already exists")
                }
            }
            commands.set("$entityKey:id", id.qualifier)

            // Create entity data.
            val properties = LiveEntityPropertyMap.create(cache, link, entityService, category, id, initialProperties).getOrElse {
                throw IllegalStateException("Failed to create live entity property map", it)
            }
            val tags: LiveEntityTagSet = LiveEntityTagSet.create(cache, link, entityService, category, id, initialTags).getOrElse {
                throw IllegalStateException("Failed to create live entity tag set", it)
            }
            val entity = LiveCloudEntity(cache, link, entityService, category, id, properties, tags)
            properties.entity = entity
            tags.entity = entity
            entity
        }

        /**
         * Loads an existing cloud entity.
         */
        suspend fun load(
            cache: CloudCache,
            link: CloudLink,
            entityService: CloudEntityServiceImpl,
            category: CloudEntityCategory,
            id: CloudId,
        ): Result<LiveCloudEntity?> = runCatching {
            val commands = cache.connection.coroutines()
            val entityKey = entityKey(category, id)

            // Check if the entity with the given id already exists.
            if ((commands.exists("$entityKey:id") ?: 0L) == 0L) {
                return@runCatching null
            }
            if (category is CloudEntityCategory.Singleton) {
                val presentId = commands.get("$entityKey:id")?.let(CloudId::fromQualifier)
                    ?: return@runCatching null

                if (presentId != id) {
                    return@runCatching null
                }
            }

            // Load entity data.
            val properties = LiveEntityPropertyMap.load(cache, link, entityService, category, id).getOrElse {
                throw IllegalStateException("Failed to load live entity property map", it)
            }
            val tags = LiveEntityTagSet.load(cache, link, entityService, category, id).getOrElse {
                throw IllegalStateException("Failed to load live entity tag set", it)
            }
            val entity = LiveCloudEntity(cache, link, entityService, category, id, properties, tags)
            properties.entity = entity
            tags.entity = entity
            properties.refreshFromCache()
            tags.refreshFromCache()
            entity
        }

        /**
         * Loads an existing cloud entity.
         */
        suspend fun load(
            cache: CloudCache,
            link: CloudLink,
            entityService: CloudEntityServiceImpl,
            category: CloudEntityCategory.Singleton,
        ): Result<LiveCloudEntity?> = runCatching {
            val commands = cache.connection.coroutines()
            val entityKey = entityKey(category)

            // Get the id of the entity.
            val id = commands.get("$entityKey:id")?.let(CloudId::fromQualifier)
                ?: return@runCatching null

            // Load entity data.
            val properties = LiveEntityPropertyMap.load(cache, link, entityService, category, id).getOrElse {
                throw IllegalStateException("Failed to load live entity property map", it)
            }
            val tags = LiveEntityTagSet.load(cache, link, entityService, category, id).getOrElse {
                throw IllegalStateException("Failed to load live entity tag set", it)
            }
            val entity = LiveCloudEntity(cache, link, entityService, category, id, properties, tags)
            properties.entity = entity
            tags.entity = entity
            properties.refreshFromCache()
            tags.refreshFromCache()
            entity
        }
    }
}
