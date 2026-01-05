package net.voxelpi.voxcloud.cloud.api.entity

import net.voxelpi.voxcloud.cloud.api.CloudId

/**
 * Tracks entities on the network with tags that meet the requirements of a given tag filter.
 * Fires [net.voxelpi.voxcloud.cloud.api.entity.event.CloudEntityMonitorEvents] when an entity starts / stops meeting the requirements.
 */
public interface CloudEntityTracker : CloudEntityMonitor {

    /**
     *  All entities that are currently being tracked.
     */
    public val entities: Map<CloudId, CloudEntitySubscription>
}
