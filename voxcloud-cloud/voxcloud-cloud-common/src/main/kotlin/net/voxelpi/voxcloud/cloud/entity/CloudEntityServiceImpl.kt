package net.voxelpi.voxcloud.cloud.entity

import io.github.oshai.kotlinlogging.KotlinLogging
import io.lettuce.core.api.coroutines
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.toSet
import kotlinx.coroutines.launch
import net.kyori.adventure.key.Key
import net.voxelpi.event.EventScope
import net.voxelpi.event.eventScope
import net.voxelpi.event.post
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.entity.AsyncCloudEntity
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityCategory
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityMonitor
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityService
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntitySubscription
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityTagIndexSubscription
import net.voxelpi.voxcloud.cloud.api.entity.event.CloudEntityLifecycleEvents
import net.voxelpi.voxcloud.cloud.api.entity.property.state.PropertyMapState
import net.voxelpi.voxcloud.cloud.api.entity.tag.state.TagSetState
import net.voxelpi.voxcloud.cloud.api.link.CloudLink
import net.voxelpi.voxcloud.cloud.api.link.registerCloudHandler
import net.voxelpi.voxcloud.cloud.api.util.KeyFilter
import net.voxelpi.voxcloud.cloud.cache.RedisCloudCache
import net.voxelpi.voxcloud.cloud.entity.tag.LiveEntityTagIndex
import net.voxelpi.voxcloud.cloud.link.protocol.cloudbound.entity.CloudBoundEntityCreatePacket
import net.voxelpi.voxcloud.cloud.link.protocol.cloudbound.entity.CloudBoundEntityDestroyPacket
import net.voxelpi.voxcloud.cloud.link.protocol.cloudbound.entity.property.CloudBoundEntityPropertyMapApplyPatchPacket
import net.voxelpi.voxcloud.cloud.link.protocol.cloudbound.entity.tag.CloudBoundEntityTagSetAddTagsPacket
import net.voxelpi.voxcloud.cloud.link.protocol.cloudbound.entity.tag.CloudBoundEntityTagSetRemoveTagsPacket
import org.jetbrains.annotations.ApiStatus
import java.util.UUID

class CloudEntityServiceImpl(
    private val cache: RedisCloudCache,
    private val link: CloudLink,
    private val coroutineScope: CoroutineScope,
) : CloudEntityService {

    override val eventScope: EventScope = eventScope()

    private val knownCategories: MutableMap<String, CloudEntityCategory> = mutableMapOf()
    private val existingEntities: MutableMap<String, MutableSet<CloudId>> = mutableMapOf()
    private val liveEntities: MutableMap<String, MutableMap<CloudId, LiveCloudEntity>> = mutableMapOf()
    private val liveTagIndices: MutableMap<String, MutableMap<Key, LiveEntityTagIndex>> = mutableMapOf()

    suspend fun init() {
        val cmd = cache.connection.coroutines()
        for (category in cmd.smembers("entity-categories:singleton").toSet()) {
            registerCategory(CloudEntityCategory.Singleton(category))
        }
        for (category in cmd.smembers("entity-categories:identified").toSet()) {
            registerCategory(CloudEntityCategory.Identified(category))
        }
        for (category in knownCategories.values) {
            val existingCategoryEntities = cmd.smembers("entities:${category.id}").map(CloudId::fromQualifier).toSet()
            existingEntities[category.id] = existingCategoryEntities.toMutableSet()
        }
        if (knownCategories.isNotEmpty()) {
            logger.debug { "Loaded ${knownCategories.size} entity categories:\n${knownCategories.keys.joinToString("\n") { "  - ${it}: ${(existingEntities[it] ?: emptyList()).joinToString(", ")}" }}" }
        } else {
            logger.debug { "Loaded 0 entity categories" }
        }

        link.registerCloudHandler { packet: CloudBoundEntityCreatePacket, _ ->
            // Get the category of the entity.
            val category = if (packet.identifiedCategory) {
                CloudEntityCategory.Identified(packet.category)
            } else {
                CloudEntityCategory.Singleton(packet.category)
            }

            registerEntityId(category, packet.id)
            handleEntityCreation(category, packet.id, null)
        }
        link.registerCloudHandler { packet: CloudBoundEntityDestroyPacket, _ ->
            // Get the category of the entity.
            val category = knownCategories[packet.category] ?: run {
                logger.warn { "Received destruction of entity ${packet.id} in unknown entity category ${packet.category}" }
                return@registerCloudHandler
            }

            handleEntityDestruction(category, packet.id)
        }
        link.registerCloudHandler { packet: CloudBoundEntityTagSetAddTagsPacket, _ ->
            // Get the category of the entity.
            val category = knownCategories[packet.category] ?: run {
                logger.warn { "Received tag set add update for unknown entity category ${packet.category} (id = ${packet.id})" }
                return@registerCloudHandler
            }

            // Update live entity if update is send by another node.
            liveEntities[category.id]?.get(packet.id)?.let { liveEntity ->
                coroutineScope.launch(Dispatchers.IO) {
                    liveEntity.handlePacket(packet)
                }
            }

            // Update tag indices.
            liveTagIndices[category.id]?.values?.forEach { it.handlePacket(packet) }
        }
        link.registerCloudHandler { packet: CloudBoundEntityTagSetRemoveTagsPacket, _ ->
            // Get the category of the entity.
            val category = knownCategories[packet.category] ?: run {
                logger.warn { "Received tag set remove update for unknown entity category ${packet.category} (id = ${packet.id})" }
                return@registerCloudHandler
            }

            // Update live entity if it exists.
            liveEntities[category.id]?.get(packet.id)?.let { liveEntity ->
                coroutineScope.launch(Dispatchers.IO) {
                    liveEntity.handlePacket(packet)
                }
            }

            // Update tag indices.
            liveTagIndices[category.id]?.values?.forEach { it.handlePacket(packet) }
        }
        link.registerCloudHandler { packet: CloudBoundEntityPropertyMapApplyPatchPacket, _ ->
            // Get the category of the entity.
            val category = knownCategories[packet.category] ?: run {
                logger.warn { "Received property map update for unknown entity category ${packet.category} (id = ${packet.id})" }
                return@registerCloudHandler
            }

            // Update live entity if update is send by another node.
            liveEntities[category.id]?.get(packet.id)?.let { liveEntity ->
                coroutineScope.launch(Dispatchers.IO) {
                    liveEntity.handlePacket(packet)
                }
            }
        }
    }

    /**
     * Fired by [net.voxelpi.voxcloud.cloud.entity.tag.LiveEntityTagSet] whenever a tag is modified via the api.
     * This is done, because the packet is not send to this node (the sending node) itself.
     */
    @ApiStatus.Internal
    internal fun handleLocalLiveEntityTagAdditions(category: CloudEntityCategory, packet: CloudBoundEntityTagSetAddTagsPacket) {
        // Update tag indices.
        liveTagIndices[category.id]?.values?.forEach { it.handlePacket(packet) }
    }

    /**
     * Fired by [net.voxelpi.voxcloud.cloud.entity.tag.LiveEntityTagSet] whenever a tag is modified via the api.
     * This is done, because the packet is not send to this node (the sending node) itself.
     */
    @ApiStatus.Internal
    internal fun handleLocalLiveEntityTagRemovals(category: CloudEntityCategory, packet: CloudBoundEntityTagSetRemoveTagsPacket) {
        // Update tag indices.
        liveTagIndices[category.id]?.values?.forEach { it.handlePacket(packet) }
    }

    override fun entityCategory(id: String): CloudEntityCategory? {
        return knownCategories[id]
    }

    override fun entityCategories(): Set<CloudEntityCategory> {
        return knownCategories.values.toSet()
    }

    override fun entityExists(category: CloudEntityCategory.Singleton): Boolean {
        return existingEntities[category.id]?.isNotEmpty() ?: false
    }

    override fun entityExists(category: CloudEntityCategory, id: CloudId): Boolean {
        return existingEntities[category.id]?.contains(id) ?: false
    }

    override fun entityExists(category: CloudEntityCategory, uniqueId: UUID): Boolean {
        return existingEntities[category.id]?.any { it.uniqueId == uniqueId } ?: false
    }

    override fun entityExists(category: CloudEntityCategory, name: String): Boolean {
        return existingEntities[category.id]?.any { it.name == name } ?: false
    }

    override fun entityCount(category: CloudEntityCategory): Int {
        return existingEntities[category.id]?.count() ?: 0
    }

    override fun entityIds(category: CloudEntityCategory): Set<CloudId> {
        return existingEntities[category.id] ?: emptySet()
    }

    override fun entityId(category: CloudEntityCategory.Singleton): CloudId? {
        return existingEntities[category.id]?.firstOrNull()
    }

    override fun entityId(category: CloudEntityCategory, name: String): CloudId? {
        return existingEntities[category.id]?.find { it.name == name }
    }

    override fun entityId(category: CloudEntityCategory, uniqueId: UUID): CloudId? {
        return existingEntities[category.id]?.find { it.uniqueId == uniqueId }
    }

    override fun entity(category: CloudEntityCategory.Singleton): AsyncCloudEntity? {
        // Get the entity id of the singleton or return null if there is no entity.
        val id = entityId(category) ?: return null

        // Check if there is a live entity for the given entity cloud id.
        (liveEntities[category.id] ?: emptyMap())[id]?.let { liveEntity ->
            return liveEntity.async()
        }

        // Create and return a new remote cloud entity for the entity.
        return RemoteCloudEntity(cache, link, this, id, category)
    }

    override fun entity(category: CloudEntityCategory, id: CloudId): AsyncCloudEntity? {
        // Check if an entity with that id exists in the given category. If not return null.
        if (existingEntities[category.id]?.contains(id) != true) {
            return null
        }

        // Check if there is a live entity for the given entity cloud id.
        (liveEntities[category.id] ?: emptyMap())[id]?.let { liveEntity ->
            return liveEntity.async()
        }

        // Create and return a new remote cloud entity for the entity.
        return RemoteCloudEntity(cache, link, this, id, category)
    }

    override fun entity(category: CloudEntityCategory, name: String): AsyncCloudEntity? {
        val id = entityId(category, name) ?: return null
        return entity(category, id)
    }

    override fun entity(category: CloudEntityCategory, uniqueId: UUID): AsyncCloudEntity? {
        val id = entityId(category, uniqueId) ?: return null
        return entity(category, id)
    }

    override fun entities(category: CloudEntityCategory): Map<CloudId, AsyncCloudEntity> {
        return entityIds(category).associateWith { id ->
            // Check if there is a live entity for the given entity cloud id.
            (liveEntities[category.id] ?: emptyMap())[id]?.let { liveEntity ->
                return@associateWith liveEntity.async()
            }

            // Create and return a new remote cloud entity for the entity.
            RemoteCloudEntity(cache, link, this, id, category)
        }
    }

    override suspend fun createEntity(category: CloudEntityCategory, id: CloudId, properties: PropertyMapState, tags: TagSetState): Result<CloudEntitySubscription> = runCatching {
        if (category.id !in knownCategories) {
            registerCategory(category)
        } else {
            check(knownCategories[category.id] == category) { "Changes in category types are not allowed (${category.id})" }
        }

        // Create the live entity.
        val entity = LiveCloudEntity.create(cache, link, this, category, id, properties, tags).getOrElse {
            throw IllegalStateException("Failed to create ${category.id} entity", it)
        }

        // Register the entity.
        liveEntities[category.id]!![entity.id] = entity
        registerEntityId(category, id)

        // Add entity id to global set.
        cache.connection.async().sadd("entities:${category.id}", id.qualifier)

        // Handle the event locally.
        handleEntityCreation(entity.category, entity.id, tags.state().data)

        // Send the event to all other nodes.
        link.sendPacketToCloud(
            CloudBoundEntityCreatePacket(
                entity.category.id,
                entity.category is CloudEntityCategory.Identified,
                entity.id
            )
        )

        // Create a subscription to the created entity.
        val subscription = entity.createSubscription().getOrThrow()
        return@runCatching subscription
    }

    override suspend fun subscribeToEntity(category: CloudEntityCategory, id: CloudId): Result<CloudEntitySubscription?> = runCatching {
        if (category.id !in knownCategories) {
            return@runCatching null
        }

        if (id !in (existingEntities[category.id] ?: emptySet())) {
            return@runCatching null
        }

        // Get the live entity.
        // If there is no live entity instance for the given entity, create it.
        val liveEntity = liveEntities[category.id]?.get(id) ?: run {
            val entity = LiveCloudEntity.load(cache, link, this, category, id).getOrThrow()
                ?: throw IllegalStateException("${category.id} entity $id not found in cache")
            liveEntities[category.id]?.put(id, entity)
            entity
        }

        // Create and return a subscription to the entity.
        liveEntity.createSubscription().getOrThrow()
    }

    override suspend fun subscribeToEntity(category: CloudEntityCategory.Singleton): Result<CloudEntitySubscription?> = runCatching {
        if (category.id !in knownCategories) {
            logger.warn { "Subscribing to unknown category ${category.id}" }
            return@runCatching null
        }

        if (existingEntities[category.id]?.isNotEmpty() != true) {
            logger.warn { "Subscribing to unknown ${category.id} entity" }
            return@runCatching null
        }

        // Get the live entity.
        // If there is no live entity instance for the given entity, create it.
        val liveEntity = liveEntities[category.id]?.values?.firstOrNull() ?: run {
            val entity = LiveCloudEntity.load(cache, link, this, category).getOrThrow()
                ?: throw IllegalStateException("${category.id} entity not found in cache")
            liveEntities[category.id]?.put(entity.id, entity)
            entity
        }

        // Create and return a subscription to the entity.
        liveEntity.createSubscription().getOrThrow()
    }

    override fun weakEntitySubscription(category: CloudEntityCategory, id: CloudId): CloudEntitySubscription? {
        if (category.id !in knownCategories) {
            return null
        }

        // Get the live entity.
        // If there is no live entity instance for the given entity, return null.
        val liveEntity = liveEntities[category.id]?.get(id) ?: return null
        return liveEntity.createWeakSubscription().getOrDefault(null)
    }

    override suspend fun weakEntitySubscription(category: CloudEntityCategory.Singleton): CloudEntitySubscription? {
        if (category.id !in knownCategories) {
            return null
        }

        // Get the live entity.
        // If there is no live entity instance for the given entity, return null.
        val liveEntity = liveEntities[category.id]?.values?.firstOrNull() ?: return null
        return liveEntity.createWeakSubscription().getOrDefault(null)
    }

    override suspend fun subscribeToTagIndex(category: CloudEntityCategory.Identified, tag: Key): Result<CloudEntityTagIndexSubscription> {
        if (category.id !in knownCategories) {
            throw IllegalArgumentException("Unknown entity category ${category.id}")
        }

        // Get the live tag index.
        // If there is no live tag index instance for the given tag index, create it.
        val liveTagIndex = liveTagIndices[category.id]?.get(tag) ?: run {
            val tagIndex = LiveEntityTagIndex.load(this, cache, category, tag).getOrThrow()
            liveTagIndices[category.id]?.put(tag, tagIndex)
            tagIndex
        }

        // Create and return a subscription to the entity.
        return liveTagIndex.createSubscription()
    }

    override suspend fun createEntityMonitor(category: CloudEntityCategory.Identified, tagFilter: KeyFilter, descriptor: String): Result<CloudEntityMonitor> = runCatching {
        if (category.id !in knownCategories) {
            registerCategory(category)
            logger.trace { "Created new entity category ${category.id} for monitor $descriptor" }
        }

        CloudEntityMonitorImpl.create(this, coroutineScope, category, tagFilter, descriptor).getOrThrow()
    }

    override suspend fun createEntityTracker(category: CloudEntityCategory.Identified, tagFilter: KeyFilter, descriptor: String): Result<CloudEntityTrackerImpl> = runCatching {
        if (category.id !in knownCategories) {
            registerCategory(category)
            logger.trace { "Created new entity category ${category.id} for tracker $descriptor" }
        }

        CloudEntityTrackerImpl.create(this, coroutineScope, category, tagFilter, descriptor).getOrThrow()
    }

    override suspend fun createEntityTracker(category: CloudEntityCategory.Singleton, tagFilter: KeyFilter, descriptor: String): Result<SingletonCloudEntityTrackerImpl> = runCatching {
        if (category.id !in knownCategories) {
            registerCategory(category)
            logger.trace { "Created new entity category ${category.id} for tracker $descriptor" }
        }

        SingletonCloudEntityTrackerImpl.create(this, coroutineScope, category, tagFilter, descriptor).getOrThrow()
    }

    /**
     * Fired whenever a cloud entity is created (both locally & on another node).
     */
    private fun handleEntityCreation(category: CloudEntityCategory, id: CloudId, initialTags: Set<Key>?) {
        val entity = liveEntities[category.id]?.get(id)
        if (entity != null) {
            eventScope.post(CloudEntityLifecycleEvents.Created.Tracked(entity))
        } else {
            eventScope.post(CloudEntityLifecycleEvents.Created.Untracked(category, id))
        }

        // Send tag index updates for all initial tags.
        if (initialTags != null) {
            for (tag in initialTags) {
                liveTagIndices[category.id]?.get(tag)?.handleEntityCreation(id)
            }
        } else {
            coroutineScope.launch(Dispatchers.IO) {
                val initialFetchedTags = entity(category, id)?.tags?.state()?.data ?: emptySet()
                for (tag in initialFetchedTags) {
                    liveTagIndices[category.id]?.get(tag)?.handleEntityCreation(id)
                }
            }
        }
    }

    private fun registerEntityId(category: CloudEntityCategory, id: CloudId) {
        // Register the entity category.
        if (category.id !in knownCategories) {
            registerCategory(category)
        } else {
            check(knownCategories[category.id] == category) { "Changes in category types are not allowed (${category.id})" }
        }

        // Register the entity id.
        existingEntities[category.id]!! += id
    }

    /**
     * Fired whenever a cloud entity is destroyed (both locally & on another node).
     * Should only be called by either [LiveCloudEntity] instance or [CloudBoundEntityDestroyPacket] handler.
     */
    @ApiStatus.Internal
    fun handleEntityDestruction(category: CloudEntityCategory, id: CloudId) {
        if (category.id !in knownCategories) {
            logger.warn { "Received destruction event for unknown entity category ${category.id} (id = ${id})" }
            return
        }

        // Unregister the entity id.
        existingEntities[category.id]?.remove(id)

        // Remove the live entity.
        val entity = liveEntities[category.id]?.remove(id)?.let { liveEntity ->
            // Post event to event scopes.
            eventScope.post(CloudEntityLifecycleEvents.Destroyed.Tracked(liveEntity))
            liveEntity.eventScope.post(CloudEntityLifecycleEvents.Destroyed.Tracked(liveEntity))

            // Deactivate the live entity.
            liveEntity.deactivate()
            liveEntity
        }
        if (entity == null) {
            // Fire event locally on node.
            eventScope.post(CloudEntityLifecycleEvents.Destroyed.Untracked(category, id))
        }

        // Send tag index updates for all initial tags.
        for (tag in liveTagIndices[category.id]?.values ?: emptyList()) {
            tag.handleEntityDestruction(id)
        }
    }

    @ApiStatus.Internal
    fun handleStopTrackingEntity(entity: LiveCloudEntity) {
        liveEntities[entity.category.id]?.remove(entity.id)
    }

    @ApiStatus.Internal
    fun handleStopTrackingTagIndex(tagIndex: LiveEntityTagIndex) {
        liveTagIndices[tagIndex.category.id]?.remove(tagIndex.tag)
    }

    private fun registerCategory(category: CloudEntityCategory) {
        knownCategories[category.id] = category
        existingEntities[category.id] = mutableSetOf()
        liveEntities[category.id] = mutableMapOf()
        liveTagIndices[category.id] = mutableMapOf()

        when (category) {
            is CloudEntityCategory.Identified -> cache.connection.async().sadd("entity-categories:identified", category.id)
            is CloudEntityCategory.Singleton -> cache.connection.async().sadd("entity-categories:singleton", category.id)
        }
    }

    companion object {
        private val logger = KotlinLogging.logger {}
    }
}
