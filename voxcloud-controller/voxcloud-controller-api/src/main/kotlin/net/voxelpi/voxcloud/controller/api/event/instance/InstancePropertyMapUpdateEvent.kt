package net.voxelpi.voxcloud.controller.api.event.instance

import net.voxelpi.voxcloud.cloud.api.entity.property.state.PropertyMapState
import net.voxelpi.voxcloud.controller.api.instance.ControllerInstance

/**
 * Fired after the property map of an instance changes.
 */
public data class InstancePropertyMapUpdateEvent(
    override val instance: ControllerInstance,
    val oldProperties: PropertyMapState,
    val newPropertyMap: PropertyMapState,
) : InstanceEvent
