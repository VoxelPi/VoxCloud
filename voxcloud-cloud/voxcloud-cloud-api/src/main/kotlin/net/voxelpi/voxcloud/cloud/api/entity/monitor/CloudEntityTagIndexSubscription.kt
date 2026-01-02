package net.voxelpi.voxcloud.cloud.api.entity.monitor

import net.voxelpi.event.EventScopeProvider
import net.voxelpi.voxcloud.cloud.api.entity.tag.TagIndex

public interface CloudEntityTagIndexSubscription : TagIndex, EventScopeProvider, AutoCloseable {

    /**
     * If the subscription is active, meaning it still receives updates about the tracked tag index.
     */
    public val active: Boolean
}
