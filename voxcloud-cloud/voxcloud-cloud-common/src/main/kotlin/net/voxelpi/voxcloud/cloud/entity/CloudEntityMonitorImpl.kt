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
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityMonitor
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityService
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityTagIndexSubscription
import net.voxelpi.voxcloud.cloud.api.entity.event.CloudEntityCreateEvent
import net.voxelpi.voxcloud.cloud.api.entity.event.CloudEntityDestroyEvent
import net.voxelpi.voxcloud.cloud.api.entity.event.CloudEntityMonitorEvents
import net.voxelpi.voxcloud.cloud.api.entity.event.TagIndexEvents
import net.voxelpi.voxcloud.cloud.api.entity.tag.TagIndex
import net.voxelpi.voxcloud.cloud.api.util.KeyFilter
import java.util.UUID

open class CloudEntityMonitorImpl protected constructor(
    protected val entityService: CloudEntityService,
    protected val coroutineScope: CoroutineScope,
    override val category: CloudEntityCategory,
    override val tagFilter: KeyFilter,
    override val descriptor: String,
    private val tagIndices: Map<Key, CloudEntityTagIndexSubscription>,
) : CloudEntityMonitor {

    override val eventScope: EventScope = eventScope()
    private val trackingEventScope = eventScope()

    override val entityIds: MutableSet<CloudId> = mutableSetOf()
    private val entityNames: MutableMap<String, CloudId> = mutableMapOf()
    private val entityUniqueIds: MutableMap<UUID, CloudId> = mutableMapOf()
    private val modificationMutex = Mutex()

    /**
     * Returns all tags of the entity with the given [id] that are relevant to the [tagFilter].
     */
    fun filteredTagsOfEntity(id: CloudId): Set<Key> {
        return tagIndices.values.filter { id in it }.map(TagIndex::tag).toSet()
    }

    override fun contains(id: CloudId): Boolean {
        return id in entityIds
    }

    override fun contains(uniqueId: UUID): Boolean {
        return uniqueId in entityUniqueIds
    }

    override fun contains(name: String): Boolean {
        return name in entityNames
    }

    override fun entityId(name: String): CloudId? {
        return entityNames[name]
    }

    override fun entityId(uniqueId: UUID): CloudId? {
        return entityUniqueIds[uniqueId]
    }

    init {
        entityService.eventScope.register(trackingEventScope)
        for (subscription in tagIndices.values) {
            subscription.eventScope.register(trackingEventScope)
        }

        // Handle entity creation events. (Entity could meet filter requirements on creation)
        trackingEventScope.on { event: CloudEntityCreateEvent ->
            if (event.entityCategory != category) {
                return@on
            }
            checkEntityFilterStatus(event.entityId)
        }

        // Handle entity destruction events. (A entity that doesn't exist anymore should no longer be in the filter)
        trackingEventScope.on { event: CloudEntityDestroyEvent ->
            if (event.entityCategory != category) {
                return@on
            }
            coroutineScope.launch(Dispatchers.IO) {
                // Make sure the entity is no longer subscribed to.
                updateEntityMonitorStatus(event.entityId, false)
            }
        }

        // Handle tag index changes.
        trackingEventScope.on { event: TagIndexEvents.AddEntity ->
            logger.trace { "Monitor $descriptor received tag index add entity event: ${event.addedEntity} ∈ ${event.tag}" }
            checkEntityFilterStatus(event.addedEntity)
        }
        trackingEventScope.on { event: TagIndexEvents.RemoveEntity ->
            logger.trace { "Monitor $descriptor received tag index remove entity event: ${event.removedEntity} ∉ ${event.tag}" }
            checkEntityFilterStatus(event.removedEntity)
        }
        trackingEventScope.on { event: TagIndexEvents.UpdateEntities ->
            logger.trace { "Monitor $descriptor received tag index update entities event: ${event.tag} = ${event.afterEntities.joinToString(", ", "{", "}")}" }
            checkEntitiesFilterStatus(event.afterEntities)
        }
    }

    protected suspend fun initialize() {
        // Subscribe to all existing valid entities.
        val entityIds = entityService.entityIds(category)
        logger.trace { "Monitor $descriptor found ${entityIds.size} entities in the category ${category.id}, filter=$tagFilter" }
        for (entity in entityIds) {
            val relevantTags = filteredTagsOfEntity(entity)
            val shouldBeTracked = relevantTags in tagFilter
            logger.trace { "  - ${entity.name} has the following tags: ${relevantTags.joinToString(", ", "{", "}")} -> $shouldBeTracked" }
            if (shouldBeTracked) {
                selectEntity(entity)
            }
        }
    }

    /**
     * Check if the entity with the given [id] meets the requirements of the filter.
     * If the result is not consistent with the current status an update is performed.
     */
    private fun checkEntityFilterStatus(id: CloudId) {
        val tags = filteredTagsOfEntity(id)
        val shouldBeTracked = tags in tagFilter
        coroutineScope.launch(Dispatchers.IO) {
            updateEntityMonitorStatus(id, shouldBeTracked)
        }
    }

    /**
     * Check if the entities with the given [ids] meets the requirements of the filter.
     * If their results are not consistent with their current status an update is performed.
     */
    private fun checkEntitiesFilterStatus(ids: Set<CloudId>) {
        if (ids.isNotEmpty()) {
            val entities = ids.associateWith { filteredTagsOfEntity(it) in tagFilter }
            coroutineScope.launch(Dispatchers.IO) {
                for ((id, status) in entities) {
                    updateEntityMonitorStatus(id, status)
                }
            }
        }
    }

    private suspend fun updateEntityMonitorStatus(id: CloudId, shouldBeSelected: Boolean) {
        val isEntitySelected = id in entityIds

        // If the "is" and "should" state are equal, we don't have to perform an action.
        if (isEntitySelected == shouldBeSelected) {
            return
        }

        if (shouldBeSelected) {
            selectEntity(id)
        } else {
            unselectEntity(id)
        }
    }

    protected open suspend fun selectEntity(id: CloudId) {
        // Entity is not tracked but should be tracked.
        modificationMutex.withLock {
            entityIds.add(id)
            entityNames[id.name] = id
            entityUniqueIds[id.uniqueId] = id
        }

        // Send event to node.
        eventScope.post(CloudEntityMonitorEvents.SelectEntity(this, id))
    }

    protected open suspend fun unselectEntity(id: CloudId) {
        modificationMutex.withLock {
            entityIds.remove(id)
            entityNames.remove(id.name)
            entityUniqueIds.remove(id.uniqueId)
        }

        // Send event to node.
        eventScope.post(CloudEntityMonitorEvents.UnselectEntity(this, id))
    }

    override fun close() {
        // Cleanup resources.
        entityService.eventScope.unregister(trackingEventScope)
        for (subscription in tagIndices.values) {
            subscription.eventScope.unregister(trackingEventScope)
            subscription.close()
        }

        // Fire close event.
        eventScope.post(CloudEntityMonitorEvents.Closed(this))

        // Fire unselect event for all selected entities.
        for (id in entityIds) {
            eventScope.post(CloudEntityMonitorEvents.UnselectEntity(this, id))
        }
        entityIds.clear()
        entityNames.clear()
        entityUniqueIds.clear()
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

            val filter = CloudEntityMonitorImpl(entityService, coroutineScope, category, tagFilter, descriptor, tagIndices)
            filter.initialize()
            filter
        }

        private val logger = KotlinLogging.logger {}
    }
}
