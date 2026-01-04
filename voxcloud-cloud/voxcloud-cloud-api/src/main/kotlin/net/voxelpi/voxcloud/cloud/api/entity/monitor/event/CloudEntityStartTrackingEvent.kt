package net.voxelpi.voxcloud.cloud.api.entity.monitor.event

import net.voxelpi.voxcloud.cloud.api.entity.monitor.CloudEntitySubscription

/**
 * Fired when an entity monitor starts to track a new entity.
 */
public data class CloudEntityStartTrackingEvent(
    public val entity: CloudEntitySubscription,
) : CloudEntityMonitorEvent
