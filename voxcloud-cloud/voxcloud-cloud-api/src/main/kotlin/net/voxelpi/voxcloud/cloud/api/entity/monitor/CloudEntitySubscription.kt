package net.voxelpi.voxcloud.cloud.api.entity.monitor

import net.voxelpi.event.EventScopeProvider
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntity

public interface CloudEntitySubscription : CloudEntity, EventScopeProvider, AutoCloseable {

    /**
     * If the subscription is active, meaning it still receives updates about the tracked entity.
     */
    public val active: Boolean

    /**
     * Removes the entity from cloud.
     * Warning: Never destroy entities that you don't have control over.
     */
    public suspend fun destroy()
}
