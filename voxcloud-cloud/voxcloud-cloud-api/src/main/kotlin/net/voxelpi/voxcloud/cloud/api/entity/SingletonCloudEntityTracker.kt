package net.voxelpi.voxcloud.cloud.api.entity

import net.voxelpi.event.EventScopeProvider
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.util.KeyFilter

public interface SingletonCloudEntityTracker : EventScopeProvider, AutoCloseable {

    /**
     * A human-readable name of this monitor.
     */
    public val descriptor: String

    /**
     * The category of entities that is monitor.
     */
    public val category: CloudEntityCategory.Singleton

    /**
     * The filter that selects the entities based on their tags.
     */
    public val tagFilter: KeyFilter

    /**
     *  The id of the cloud entity.
     */
    public val entityId: CloudId?

    /**
     *  The singleton cloud entity.
     */
    public val entity: CloudEntitySubscription?

    /**
     * If the monitor has selected an entity.
     */
    public fun exists(): Boolean {
        return entity != null
    }
}
