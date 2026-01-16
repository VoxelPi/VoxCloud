package net.voxelpi.voxcloud.cloud.api.entity

import net.voxelpi.event.EventScopeProvider
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.util.KeyFilter
import java.util.UUID

/**
 * Monitors the network for entities with tags that meet the requirements of a given tag filter.
 * Fires [net.voxelpi.voxcloud.cloud.api.entity.event.CloudEntityMonitorEvents] when an entity starts / stops meeting the requirements.
 */
public interface CloudEntityMonitor : EventScopeProvider, AutoCloseable {

    /**
     * A human-readable name of this monitor.
     */
    public val descriptor: String

    /**
     * The category of entities that is monitor.
     */
    public val category: CloudEntityCategory.Identified

    /**
     * The filter that selects the entities based on their tags.
     */
    public val tagFilter: KeyFilter

    /**
     *  The ids of all entities with tags that currently meet the filter criteria.
     */
    public val entityIds: Set<CloudId>

    /**
     * If the monitor has selected an entity with the given [id].
     */
    public operator fun contains(id: CloudId): Boolean

    /**
     * If the monitor has selected an entity with the given [uniqueId].
     */
    public operator fun contains(uniqueId: UUID): Boolean

    /**
     * If the monitor has selected an entity with the given [name].
     */
    public operator fun contains(name: String): Boolean

    /**
     * Returns the entity id for a selected entity with the given [name] or null if no such entity is selected.
     */
    public fun entityId(name: String): CloudId?

    /**
     * Returns the entity id for the selected entity with the given [uniqueId] or null if no such entity is selected.
     */
    public fun entityId(uniqueId: UUID): CloudId?
}
