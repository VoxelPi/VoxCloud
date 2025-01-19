package net.voxelpi.voxcloud.cloud.link.protocol.controllerbound

import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.instance.CloudInstanceLifecycleState
import net.voxelpi.voxcloud.cloud.api.link.protocol.PacketIdentifier
import net.voxelpi.voxcloud.cloud.api.link.protocol.controllerbound.ControllerBoundPacket

@PacketIdentifier("voxcloud", "instance/lifecycle/update")
@JvmRecord
data class ControllerBoundInstanceLifecycleUpdatePacket(
    val instanceId: CloudId,
    val lifecycleState: CloudInstanceLifecycleState,
) : ControllerBoundPacket
