package net.voxelpi.voxcloud.cloud.api.entity

import net.voxelpi.voxcloud.cloud.api.CloudId
import java.util.UUID

/**
 * Tracks entities on the network with tags that meet the requirements of a given tag filter.
 * Fires [net.voxelpi.voxcloud.cloud.api.entity.event.CloudEntityMonitorEvents] when an entity starts / stops meeting the requirements.
 */
public interface CloudEntityTracker : CloudEntityMonitor {

    /**
     *  All entities that are currently being tracked.
     */
    public val entities: Map<CloudId, CloudEntitySubscription>

    /**
     * Gets the tracked entity with the given [id] or null if no such entity is tracked.
     */
    public operator fun get(id: CloudId): CloudEntitySubscription?

    /**
     * Gets the tracked entity with the given [uniqueId] or null if no such entity is tracked.
     */
    public operator fun get(uniqueId: UUID): CloudEntitySubscription?

    /**
     * Gets the tracked entity with the given [name] or null if no such entity is tracked.
     */
    public operator fun get(name: String): CloudEntitySubscription?
}
