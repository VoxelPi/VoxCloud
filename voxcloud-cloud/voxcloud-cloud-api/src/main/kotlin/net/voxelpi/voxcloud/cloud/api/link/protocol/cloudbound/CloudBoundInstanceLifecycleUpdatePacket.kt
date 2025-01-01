package net.voxelpi.voxcloud.cloud.api.link.protocol.cloudbound

import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.instance.CloudInstanceLifecycleState
import net.voxelpi.voxcloud.cloud.api.link.protocol.PacketIdentifier

@PacketIdentifier("voxcloud", "instance/lifecycle/update")
@JvmRecord
public data class CloudBoundInstanceLifecycleUpdatePacket(
    val instanceId: CloudId,
    val lifecycleState: CloudInstanceLifecycleState,
) : CloudBoundPacket
