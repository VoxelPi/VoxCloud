package net.voxelpi.voxcloud.cloud.api.link.protocol.controllerbound

import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.instance.CloudInstanceLifecycleState
import net.voxelpi.voxcloud.cloud.api.link.protocol.PacketIdentifier

@PacketIdentifier("voxcloud", "instance/lifecycle/update")
@JvmRecord
public data class ControllerBoundInstanceLifecycleUpdatePacket(
    val instanceId: CloudId,
    val lifecycleState: CloudInstanceLifecycleState,
) : ControllerBoundPacket
