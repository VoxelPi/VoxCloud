package net.voxelpi.voxcloud.cloud.api.link.protocol.cloudbound

import net.voxelpi.voxcloud.cloud.api.NetworkId
import net.voxelpi.voxcloud.cloud.api.instance.CloudInstanceLifecycleState
import net.voxelpi.voxcloud.cloud.api.link.protocol.PacketIdentifier

@PacketIdentifier("voxcloud", "service/lifecycle/update")
@JvmRecord
public data class CloudBoundServiceLifecycleUpdatePacket(
    val service: NetworkId,
    val lifecycle: CloudInstanceLifecycleState,
) : CloudBoundPacket
