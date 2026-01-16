package net.voxelpi.voxcloud.cloud.api.entity.event

import net.voxelpi.voxcloud.cloud.api.entity.CloudEntitySubscription
import net.voxelpi.voxcloud.cloud.api.entity.SingletonCloudEntityTracker

public sealed interface SingletonCloudEntityTrackerEvents {

    /**
     * An event that is fired when a singleton entity starts being tracked.
     * @property tacker The tacker that caused this event to be fired.
     * @property entity The entity that is now tracked.
     */
    @JvmRecord
    public data class StartTrackingEntity(
        val tacker: SingletonCloudEntityTracker,
        val entity: CloudEntitySubscription,
    ) : SingletonCloudEntityTrackerEvents

    /**
     * An event that is fired when a singleton entity stops meeting the requirements of an entity filter.
     * @property tacker The tacker that caused this event to be fired.
     * @property entity The entity that is now no longer tracked.
     */
    @JvmRecord
    public data class StopTrackingEntity(
        val tacker: SingletonCloudEntityTracker,
        val entity: CloudEntitySubscription,
    ) : SingletonCloudEntityTrackerEvents

    /**
     * An event that is fired when a singleton entity tacker is closed.
     * @property tacker The tacker that caused this event be fired.
     */
    @JvmRecord
    public data class Closed(
        val tacker: SingletonCloudEntityTracker,
    ) : SingletonCloudEntityTrackerEvents
}
