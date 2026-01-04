package net.voxelpi.voxcloud.cloud.api.entity.monitor.event

import net.voxelpi.voxcloud.cloud.api.entity.monitor.CloudEntitySubscription

/**
 * Fired when an entity monitor stop tracking an entity.
 */
public data class CloudEntityStopTrackingEvent(
    public val entity: CloudEntitySubscription,
) : CloudEntityMonitorEvent
