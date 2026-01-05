package net.voxelpi.voxcloud.cloud.api.entity.event

import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityMonitor
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntitySubscription
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityTracker

public sealed interface CloudEntityMonitorEvents {

    /**
     * An event that is fired when an entity starts meeting the requirements of a monitors filter.
     * @property monitor The monitor that caused this event to be fired.
     * @property entityId The id of the entity that now meets the requirements of the monitors filter.
     */
    @JvmRecord
    public data class SelectEntity(
        val monitor: CloudEntityMonitor,
        val entityId: CloudId,
    ) : CloudEntityMonitorEvents

    /**
     * An event that is fired when an entity stops meeting the requirements of a monitors filter.
     * @property monitor The filter that caused this event to be fired.
     * @property entityId The id of the entity that now no longer meets the requirements of the monitors filter.
     */
    @JvmRecord
    public data class UnselectEntity(
        val monitor: CloudEntityMonitor,
        val entityId: CloudId,
    ) : CloudEntityMonitorEvents

    /**
     * An event that is fired when an entity starts being monitored.
     * @property tacker The monitor that caused this event to be fired.
     * @property entity The entity that is now tracked.
     */
    @JvmRecord
    public data class StartTrackingEntity(
        val tacker: CloudEntityTracker,
        val entity: CloudEntitySubscription,
    ) : CloudEntityMonitorEvents

    /**
     * An event that is fired when an entity stops meeting the requirements of an entity filter.
     * @property tacker The monitor that caused this event to be fired.
     * @property entity The entity that is now no longer tracked.
     */
    @JvmRecord
    public data class StopTrackingEntity(
        val tacker: CloudEntityTracker,
        val entity: CloudEntitySubscription,
    ) : CloudEntityMonitorEvents

    /**
     * An event that is fired when an entity monitor is closed.
     * @property monitor The monitor that caused this event be fired.
     */
    @JvmRecord
    public data class Closed(
        val monitor: CloudEntityMonitor,
    ) : CloudEntityMonitorEvents
}
