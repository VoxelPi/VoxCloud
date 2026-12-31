package net.voxelpi.voxcloud.controller.api.event.instance

import net.voxelpi.voxcloud.cloud.api.instance.InstanceLifecycleState
import net.voxelpi.voxcloud.controller.api.instance.ControllerInstance

public data class InstanceLifecycleChangeEvent(
    override val instance: ControllerInstance,
    val oldLifecycleState: InstanceLifecycleState,
    val newLifecycleState: InstanceLifecycleState,
) : InstanceEvent
