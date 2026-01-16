package net.voxelpi.voxcloud.cloud.api.entity

import net.kyori.adventure.key.Key
import net.voxelpi.event.EventScope
import net.voxelpi.event.EventScopeProvider
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.entity.property.state.PropertyMapState
import net.voxelpi.voxcloud.cloud.api.entity.tag.state.TagSetState
import net.voxelpi.voxcloud.cloud.api.util.KeyFilter
import java.util.UUID

/**
 * Manages cloud entities
 */
public interface CloudEntityService : EventScopeProvider {

    /**
     * The event scope of the entity service.
     * Receives entity create & destroy events.
     */
    override val eventScope: EventScope

    /**
     * Gets the cloud entity category with the given id, or null if no such category exists.
     */
    public fun entityCategory(id: String): CloudEntityCategory?

    /**
     * Gets all currently registered cloud entity categories.
     */
    public fun entityCategories(): Set<CloudEntityCategory>

    /**
     * Check if an entity in the given singleton [category] exists.
     * Since [category] is a singleton, there must be at most one entity in that category.
     */
    public fun entityExists(category: CloudEntityCategory.Singleton): Boolean

    /**
     * Check if an entity in the given [category] exists with the given [id].
     */
    public fun entityExists(category: CloudEntityCategory, id: CloudId): Boolean

    /**
     * Check if an entity in the given [category] exists with the given [uniqueId].
     */
    public fun entityExists(category: CloudEntityCategory, uniqueId: UUID): Boolean

    /**
     * Check if an entity in the given [category] exists with the given [name].
     */
    public fun entityExists(category: CloudEntityCategory, name: String): Boolean

    /**
     * Returns the number of entities that currently exist in the given [category].
     */
    public fun entityCount(category: CloudEntityCategory): Int

    /**
     * Gets the cloud id of the [category] singleton entity.
     * Since [category] is a singleton, there must be at most one entity in that category.
     */
    public fun entityId(category: CloudEntityCategory.Singleton): CloudId?

    /**
     * Gets the cloud id of the [category] entity with the given [name].
     */
    public fun entityId(category: CloudEntityCategory, name: String): CloudId?

    /**
     * Gets the cloud id of the [category] entity with the given [uniqueId].
     */
    public fun entityId(category: CloudEntityCategory, uniqueId: UUID): CloudId?

    /**
     * Returns the cloud ids of all entities that are currently registered on the cloud.
     */
    public fun entityIds(category: CloudEntityCategory): Set<CloudId>

    /**
     * Gets the [category] entity.
     * Since [category] is a singleton, there must be at most one entity in that category.
     */
    public fun entity(category: CloudEntityCategory.Singleton): AsyncCloudEntity?

    /**
     * Gets the [category] entity with the given [id].
     */
    public fun entity(category: CloudEntityCategory, id: CloudId): AsyncCloudEntity?

    /**
     * Gets the [category] entity with the given [name].
     */
    public fun entity(category: CloudEntityCategory, name: String): AsyncCloudEntity?

    /**
     * Gets the [category] entity with the given [uniqueId].
     */
    public fun entity(category: CloudEntityCategory, uniqueId: UUID): AsyncCloudEntity?

    /**
     * Gets all entities of the given [category].
     */
    public fun entities(category: CloudEntityCategory): Map<CloudId, AsyncCloudEntity>

    /**
     * Creates a new cloud entity and subscribes to it.
     *
     * @param category The category in which the entity should be created.
     * @param id The id of the entity.
     * @param properties The initial properties of the entity.
     * @param tags The initial tags of the entity.
     */
    public suspend fun createEntity(
        category: CloudEntityCategory,
        id: CloudId,
        properties: PropertyMapState,
        tags: TagSetState,
    ): Result<CloudEntitySubscription>

    public suspend fun subscribeToEntity(
        category: CloudEntityCategory,
        id: CloudId,
    ): Result<CloudEntitySubscription?>

    public suspend fun subscribeToEntity(
        category: CloudEntityCategory.Singleton,
    ): Result<CloudEntitySubscription?>

    /**
     * Gets a weak subscription to a live entity instance if a live entity instance exists for that entity.
     */
    public fun weakEntitySubscription(
        category: CloudEntityCategory,
        id: CloudId,
    ): CloudEntitySubscription?

    /**
     * Gets a weak subscription to a live entity instance if a live entity instance exists for that entity.
     */
    public suspend fun weakEntitySubscription(
        category: CloudEntityCategory.Singleton,
    ): CloudEntitySubscription?

    public suspend fun subscribeToTagIndex(
        category: CloudEntityCategory.Identified,
        tag: Key,
    ): Result<CloudEntityTagIndexSubscription>

    /**
     * Creates a new [CloudEntityMonitor] for the given [category].
     */
    public suspend fun createEntityMonitor(
        category: CloudEntityCategory.Identified,
        tagFilter: KeyFilter,
        descriptor: String = "identified ${category.id} filter",
    ): Result<CloudEntityMonitor>

    /**
     * Creates a new [CloudEntityTracker] for the given [category].
     */
    public suspend fun createEntityTracker(
        category: CloudEntityCategory.Identified,
        tagFilter: KeyFilter,
        descriptor: String = "identified ${category.id} monitor",
    ): Result<CloudEntityTracker>

    /**
     * Creates a new [SingletonCloudEntityTracker] for the given [category].
     */
    public suspend fun createEntityTracker(
        category: CloudEntityCategory.Singleton,
        tagFilter: KeyFilter,
        descriptor: String = "singleton ${category.id} monitor",
    ): Result<SingletonCloudEntityTracker>
}
