package net.voxelpi.voxcloud.cloud.entity

import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import net.kyori.adventure.key.Key
import net.voxelpi.event.EventScope
import net.voxelpi.event.eventScope
import net.voxelpi.event.on
import net.voxelpi.event.post
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityCategory
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityService
import net.voxelpi.voxcloud.cloud.api.entity.event.CloudEntityCreateEvent
import net.voxelpi.voxcloud.cloud.api.entity.event.CloudEntityDestroyEvent
import net.voxelpi.voxcloud.cloud.api.entity.event.CloudTagIndexAddEntityEvent
import net.voxelpi.voxcloud.cloud.api.entity.event.CloudTagIndexRemoveEntityEvent
import net.voxelpi.voxcloud.cloud.api.entity.event.CloudTagIndexUpdateEntitiesEvent
import net.voxelpi.voxcloud.cloud.api.entity.monitor.CloudEntityMonitor
import net.voxelpi.voxcloud.cloud.api.entity.monitor.CloudEntitySubscription
import net.voxelpi.voxcloud.cloud.api.entity.monitor.CloudEntityTagIndexSubscription
import net.voxelpi.voxcloud.cloud.api.entity.monitor.event.CloudEntityMonitorEvent
import net.voxelpi.voxcloud.cloud.api.entity.monitor.event.CloudEntityStartTrackingEvent
import net.voxelpi.voxcloud.cloud.api.entity.monitor.event.CloudEntityStopTrackingEvent
import net.voxelpi.voxcloud.cloud.api.entity.tag.TagIndex
import net.voxelpi.voxcloud.cloud.api.util.KeyFilter

class CloudEntityMonitorImpl private constructor(
    private val entityService: CloudEntityService,
    private val coroutineScope: CoroutineScope,
    override val category: CloudEntityCategory,
    override val tagFilter: KeyFilter,
    val descriptor: String,
    private val tagIndices: Map<Key, CloudEntityTagIndexSubscription>,
) : CloudEntityMonitor {

    override val eventScope: EventScope = eventScope()

    private val trackingEventScope = eventScope()

    override val trackedEntities: MutableMap<CloudId, CloudEntitySubscription> = mutableMapOf()
    private val modificationMutex = Mutex()

    init {
        entityService.eventScope.register(trackingEventScope)
        for (subscription in tagIndices.values) {
            subscription.eventScope.register(trackingEventScope)
        }

        trackingEventScope.on { event: CloudEntityCreateEvent ->
            if (event.entityCategory != category) {
                return@on
            }
            checkEntityTrackStatus(event.entityId)
        }
        trackingEventScope.on { event: CloudEntityDestroyEvent ->
            if (event.entityCategory != category) {
                return@on
            }
            coroutineScope.launch(Dispatchers.IO) {
                // Make sure the entity is no longer subscribed to.
                updateEntityTrackStatus(event.entityId, false)
            }
        }

        trackingEventScope.on { event: CloudTagIndexAddEntityEvent ->
            logger.debug { "Monitor $descriptor received tag index add entity event: ${event.addedEntity} ∈ ${event.tag}" }
            checkEntityTrackStatus(event.addedEntity)
        }
        trackingEventScope.on { event: CloudTagIndexRemoveEntityEvent ->
            logger.debug { "Monitor $descriptor received tag index remove entity event: ${event.removedEntity} ∉ ${event.tag}" }
            checkEntityTrackStatus(event.removedEntity)
        }
        trackingEventScope.on { event: CloudTagIndexUpdateEntitiesEvent ->
            logger.debug { "Monitor $descriptor received tag index update entities event: ${event.tag} = ${event.afterEntities.joinToString(", ", "{", "}")}" }
            checkEntitiesTrackStatus(event.afterEntities)
        }
    }

    /**
     * Returns all tags of the entity with the given [id] that are relevant to the [tagFilter] of this monitor.
     */
    private fun relevantTagsOfEntity(id: CloudId): Set<Key> {
        return tagIndices.values.filter { id in it }.map(TagIndex::tag).toSet()
    }

    private suspend fun initialize() {
        // Subscribe to all existing valid entities.
        val entityIds = entityService.entityIds(category)
        logger.debug { "Monitor $descriptor found ${entityIds.size} entities in the category $category, filter=$tagFilter" }
        for (entity in entityIds) {
            val relevantTags = relevantTagsOfEntity(entity)
            val shouldBeTracked = relevantTags in tagFilter
            logger.debug { "  - ${entity.name} has the following tags: ${relevantTags.joinToString(", ", "{", "}")} -> $shouldBeTracked" }
            if (shouldBeTracked) {
                subscribeToEntity(entity)
            }
        }
    }

    /**
     * Check if the entity with the given [id] should be tracked.
     * If the tracking status is not consistent with the current tracking state an update is performed.
     */
    private fun checkEntityTrackStatus(id: CloudId) {
        val tags = relevantTagsOfEntity(id)
        val shouldBeTracked = tags in tagFilter
        coroutineScope.launch(Dispatchers.IO) {
            updateEntityTrackStatus(id, shouldBeTracked)
        }
    }

    /**
     * Check if the entities with the given [ids] should be tracked.
     * If their tracking status is not consistent with their current tracking state an update is performed.
     */
    private fun checkEntitiesTrackStatus(ids: Set<CloudId>) {
        if (ids.isNotEmpty()) {
            val entities = ids.associateWith { relevantTagsOfEntity(it) in tagFilter }
            coroutineScope.launch(Dispatchers.IO) {
                for ((id, status) in entities) {
                    updateEntityTrackStatus(id, status)
                }
            }
        }
    }

    private suspend fun updateEntityTrackStatus(id: CloudId, shouldBeTracked: Boolean) {
        val isEntityTracked = id in trackedEntities

        // If the "is" and "should" state are equal, we don't have to perform an action.
        if (isEntityTracked == shouldBeTracked) {
            return
        }

        if (shouldBeTracked) {
            subscribeToEntity(id)
        } else {
            unsubscribeFromEntity(id)
        }
    }

    private suspend fun subscribeToEntity(id: CloudId) {
        // Entity is not tracked but should be tracked.
        val subscription = entityService.subscribeToEntity(category, id).getOrElse {
            logger.error(it) { "Monitor $descriptor failed to subscribe to ${category.id} entity $id in monitor" }
            return
        } ?: run {
            logger.error { "Monitor $descriptor tried to subscribe to missing ${category.id} entity $id in monitor" }
            return
        }

        modificationMutex.withLock {
            // Register the entity.
            trackedEntities[subscription.id] = subscription

            // Add subscription as source to this event scope.
            subscription.eventScope.register(eventScope)
        }

        // Send event to node.
        eventScope.post(CloudEntityStartTrackingEvent(subscription))
    }

    private suspend fun unsubscribeFromEntity(id: CloudId) {
        val subscription = modificationMutex.withLock {
            // Entity is tracked but not should be tracked.
            val subscription = trackedEntities.remove(id) ?: run {
                logger.error { "Monitor $descriptor tried to unsubscribe to missing ${category.id} entity $id in monitor" }
                return
            }

            // Remove subscription as source from this event scope.
            subscription.eventScope.unregister(eventScope)
            subscription
        }

        // Send event to node.
        eventScope.post(CloudEntityStopTrackingEvent(subscription))
    }

    override fun close() {
        eventScope.post(CloudEntityMonitorEvent.Close)
        for (subscription in tagIndices.values) {
            subscription.eventScope.unregister(trackingEventScope)
            subscription.close()
        }
        for (subscription in trackedEntities.values) {
            subscription.eventScope.unregister(eventScope)
            eventScope.post(CloudEntityStopTrackingEvent(subscription))
            subscription.close()
        }
        trackedEntities.clear()
        entityService.eventScope.unregister(trackingEventScope)
    }

    companion object {
        suspend fun create(
            entityService: CloudEntityService,
            coroutineScope: CoroutineScope,
            category: CloudEntityCategory.Identified,
            tagFilter: KeyFilter,
            descriptor: String,
        ): Result<CloudEntityMonitorImpl> = runCatching {
            val relevantTags = tagFilter.keys
            val tagIndices = relevantTags.associateWith { tag ->
                entityService.subscribeToTagIndex(category, tag).getOrElse { exception ->
                    throw IllegalStateException("Monitor $descriptor failed to subscribe to ${category.id} tag set $tag", exception)
                }
            }

            val monitor = CloudEntityMonitorImpl(entityService, coroutineScope, category, tagFilter, descriptor, tagIndices)
            monitor.initialize()
            monitor
        }

        private val logger = KotlinLogging.logger {}
    }
}
