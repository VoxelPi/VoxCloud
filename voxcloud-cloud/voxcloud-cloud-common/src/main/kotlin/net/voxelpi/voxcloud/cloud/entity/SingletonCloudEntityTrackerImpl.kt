package net.voxelpi.voxcloud.cloud.entity

import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import net.voxelpi.event.EventScope
import net.voxelpi.event.eventScope
import net.voxelpi.event.on
import net.voxelpi.event.post
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityCategory
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityService
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntitySubscription
import net.voxelpi.voxcloud.cloud.api.entity.SingletonCloudEntityTracker
import net.voxelpi.voxcloud.cloud.api.entity.event.CloudEntityLifecycleEvents
import net.voxelpi.voxcloud.cloud.api.entity.event.SingletonCloudEntityTrackerEvents
import net.voxelpi.voxcloud.cloud.api.util.KeyFilter

class SingletonCloudEntityTrackerImpl private constructor(
    private val entityService: CloudEntityService,
    private val coroutineScope: CoroutineScope,
    override val category: CloudEntityCategory.Singleton,
    override val tagFilter: KeyFilter,
    override val descriptor: String,
) : SingletonCloudEntityTracker {

    override val eventScope: EventScope = eventScope()
    private val trackingEventScope = eventScope()

    private var existingEntity: CloudEntitySubscription? = null

    override val entityId: CloudId?
        get() = entity?.id

    override var entity: CloudEntitySubscription? = null
        private set

    init {
        entityService.eventScope.register(trackingEventScope)

        // Handle entity creation events. (Entity could meet filter requirements on creation)
        trackingEventScope.on { event: CloudEntityLifecycleEvents.Created ->
            if (event.entityCategory != category) {
                return@on
            }

            existingEntity?.let { entity ->
                logger.error { "Tracker ${descriptor}: A entity already exists for the singleton category ${category.id}: ${entity.id}" }
                return@on
            }

            coroutineScope.launch(Dispatchers.IO) {
                // Internally subscribe to singleton entity for tag events.
                existingEntity = entityService.subscribeToEntity(category).getOrElse {
                    logger.error(it) { "Tracker ${descriptor}: Failed to subscribe to ${category.id} singleton entity '${event.entityId}' (${event.entityId.uniqueId})" }
                    return@launch
                }

                // Check if the entity should be tracked.
                checkEntityFilterStatus()
            }
        }

        // Handle entity destruction events. (A entity that doesn't exist anymore should no longer be in the filter)
        trackingEventScope.on { event: CloudEntityLifecycleEvents.Destroyed ->
            if (event.entityCategory != category) {
                return@on
            }

            if (existingEntity == null) {
                logger.error { "Tracker ${descriptor}: No ${category.id} singleton entity is currently tracked" }
                return@on
            }

            coroutineScope.launch(Dispatchers.IO) {
                // Make sure the entity is no longer subscribed to.
                updateEntityTrackingStatus(false)
                existingEntity?.close()
                existingEntity = null
            }
        }
    }

    private suspend fun initialize() {
        // Subscribe to any existing singleton entity.
        entityService.entityId(category)?.let { entityId ->
            logger.trace { "Tracker $descriptor found ${category.id} singleton entity" }

            existingEntity = entityService.subscribeToEntity(category).getOrElse {
                logger.error(it) { "Tracker ${descriptor}: Failed to subscribe to ${category.id} singleton entity '${entityId}' (${entityId.uniqueId}) during initialization" }
                return@let
            }
            checkEntityFilterStatus()
        }
    }

    override fun close() {
        // Cleanup resources.
        entityService.eventScope.unregister(trackingEventScope)

        // Fire close event.
        eventScope.post(SingletonCloudEntityTrackerEvents.Closed(this))

        // Fire unselect event for entity if present.
        entity?.let { subscription ->
            subscription.eventScope.unregister(eventScope)
            eventScope.post(SingletonCloudEntityTrackerEvents.StopTrackingEntity(this, subscription))
        }
        entity = null

        // Close subscription.
        existingEntity?.close()
        existingEntity = null
    }

    /**
     * Check if the singleton entity meets the requirements of the filter.
     * If the result is not consistent with the current status an update is performed.
     */
    private fun checkEntityFilterStatus() {
        val existingEntity = existingEntity ?: return
        val shouldBeTracked = existingEntity.tags.state().data in tagFilter
        coroutineScope.launch(Dispatchers.IO) {
            updateEntityTrackingStatus(shouldBeTracked)
        }
    }

    private fun updateEntityTrackingStatus(shouldBeSelected: Boolean) {
        val isEntitySelected = entity != null

        // If the "is" and "should" state are equal, we don't have to perform an action.
        if (isEntitySelected == shouldBeSelected) {
            return
        }

        if (shouldBeSelected) {
            selectEntity()
        } else {
            unselectEntity()
        }
    }

    private fun selectEntity() {
        // Entity is not tracked but should be tracked.
        val existingEntity = existingEntity ?: run {
            logger.error { "Tracker $descriptor tried to subscribe to missing ${category.id} singleton entity" }
            return
        }

        entity = existingEntity

        // Send event to node.
        eventScope.post(SingletonCloudEntityTrackerEvents.StartTrackingEntity(this, existingEntity))
        existingEntity.eventScope.unregister(eventScope)
    }

    private fun unselectEntity() {
        // Entity is tracked but not should be tracked.
        val entity = entity ?: run {
            logger.error { "Tracker $descriptor tried to unsubscribe from missing ${category.id} singleton entity" }
            return
        }

        entity.eventScope.unregister(eventScope)
        eventScope.post(SingletonCloudEntityTrackerEvents.StopTrackingEntity(this, entity))
        this.entity = null
    }

    companion object {
        suspend fun create(
            entityService: CloudEntityService,
            coroutineScope: CoroutineScope,
            category: CloudEntityCategory.Singleton,
            tagFilter: KeyFilter,
            descriptor: String,
        ): Result<SingletonCloudEntityTrackerImpl> = runCatching {
            val tracker = SingletonCloudEntityTrackerImpl(entityService, coroutineScope, category, tagFilter, descriptor)
            tracker.initialize()
            tracker
        }

        private val logger = KotlinLogging.logger {}
    }
}
