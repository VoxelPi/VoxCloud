package net.voxelpi.voxcloud.cloud.api.entity

import net.voxelpi.event.EventScopeProvider
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.util.KeyFilter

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
    public val category: CloudEntityCategory

    /**
     * The filter that selects the entities based on their tags.
     */
    public val tagFilter: KeyFilter

    /**
     *  The ids of all entities with tags that currently meet the filter criteria.
     */
    public val entityIds: Set<CloudId>
}
