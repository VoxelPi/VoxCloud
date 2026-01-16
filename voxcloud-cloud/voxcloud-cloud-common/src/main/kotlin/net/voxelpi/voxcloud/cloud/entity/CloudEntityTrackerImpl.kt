package net.voxelpi.voxcloud.cloud.entity

import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import net.kyori.adventure.key.Key
import net.voxelpi.event.EventScope
import net.voxelpi.event.eventScope
import net.voxelpi.event.post
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityCategory
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityService
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntitySubscription
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityTagIndexSubscription
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityTracker
import net.voxelpi.voxcloud.cloud.api.entity.event.CloudEntityMonitorEvents
import net.voxelpi.voxcloud.cloud.api.util.KeyFilter
import java.util.UUID

class CloudEntityTrackerImpl private constructor(
    entityService: CloudEntityService,
    coroutineScope: CoroutineScope,
    category: CloudEntityCategory.Identified,
    tagFilter: KeyFilter,
    descriptor: String,
    tagIndices: Map<Key, CloudEntityTagIndexSubscription>,
) : CloudEntityMonitorImpl(entityService, coroutineScope, category, tagFilter, descriptor, tagIndices), CloudEntityTracker {

    override val eventScope: EventScope = eventScope()

    override val entities: MutableMap<CloudId, CloudEntitySubscription> = mutableMapOf()
    private val modificationMutex = Mutex()

    override fun get(id: CloudId): CloudEntitySubscription? {
        return entities[id]
    }

    override fun get(name: String): CloudEntitySubscription? {
        return entities[entityId(name)]
    }

    override fun get(uniqueId: UUID): CloudEntitySubscription? {
        return entities[entityId(uniqueId)]
    }

    override suspend fun selectEntity(id: CloudId) {
        super.selectEntity(id)

        // Subscribe to entity.
        val subscription = entityService.subscribeToEntity(category, id).getOrElse {
            logger.error(it) { "Tracker $descriptor failed to subscribe to ${category.id} entity $id in monitor" }
            return
        } ?: run {
            logger.error { "Tracker $descriptor tried to subscribe to missing ${category.id} entity $id in monitor" }
            return
        }
        modificationMutex.withLock {
            // Register the entity.
            entities[subscription.id] = subscription

            // Add subscription as source to this event scope.
            subscription.eventScope.register(eventScope)
        }

        // Send event to node.
        eventScope.post(CloudEntityMonitorEvents.StartTrackingEntity(this, subscription))
    }

    override suspend fun unselectEntity(id: CloudId) {
        super.unselectEntity(id)

        // Unsubscribe from entity.
        val subscription = modificationMutex.withLock {
            // Entity is tracked but not should be tracked.
            val subscription = entities.remove(id) ?: run {
                logger.error { "Tracker $descriptor tried to unsubscribe to missing ${category.id} entity $id in monitor" }
                return
            }

            // Remove subscription as source from this event scope.
            subscription.eventScope.unregister(eventScope)
            subscription
        }

        // Send event to node.
        eventScope.post(CloudEntityMonitorEvents.StopTrackingEntity(this, subscription))
    }

    override fun close() {
        // Cleanup monitor.
        super.close()

        // Unsubscribe from all subscribed entities.
        for (subscription in entities.values) {
            subscription.eventScope.unregister(eventScope)
            eventScope.post(CloudEntityMonitorEvents.StopTrackingEntity(this, subscription))
            subscription.close()
        }
        entities.clear()
    }

    companion object {
        suspend fun create(
            entityService: CloudEntityService,
            coroutineScope: CoroutineScope,
            category: CloudEntityCategory.Identified,
            tagFilter: KeyFilter,
            descriptor: String,
        ): Result<CloudEntityTrackerImpl> = runCatching {
            val relevantTags = tagFilter.keys
            val tagIndices = relevantTags.associateWith { tag ->
                entityService.subscribeToTagIndex(category, tag).getOrElse { exception ->
                    throw IllegalStateException("Tracker $descriptor failed to subscribe to ${category.id} tag set $tag", exception)
                }
            }

            val tracker = CloudEntityTrackerImpl(entityService, coroutineScope, category, tagFilter, descriptor, tagIndices)
            tracker.initialize()
            tracker
        }

        private val logger = KotlinLogging.logger {}
    }
}
