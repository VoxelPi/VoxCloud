package net.voxelpi.voxcloud.cloud.api.entity.monitor.event

/**
 * An event fired by a cloud entity monitor.
 */
public sealed interface CloudEntityMonitorEvent {

    /**
     * Fired when the monitor is closed.
     */
    public data object Close : CloudEntityMonitorEvent
}
