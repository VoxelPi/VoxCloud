package net.voxelpi.voxcloud.cloud.api.entity.monitor

import net.voxelpi.event.EventScopeProvider
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityCategory
import net.voxelpi.voxcloud.cloud.api.util.KeyFilter

public interface CloudEntityMonitor : EventScopeProvider, AutoCloseable {

    /**
     * The category of entities that is tracked.
     */
    public val category: CloudEntityCategory

    /**
     * The tag filter that selects which entities should be tracked.
     */
    public val tagFilter: KeyFilter

    /**
     *  All entities that are currently being tracked.
     */
    public val trackedEntities: Map<CloudId, CloudEntitySubscription>
}
