package net.voxelpi.voxcloud.network.api.link.protocol.cloudbound

import net.voxelpi.voxcloud.network.api.NetworkId
import net.voxelpi.voxcloud.network.api.link.protocol.PacketIdentifier
import net.voxelpi.voxcloud.network.api.service.ServiceLifecycle

@PacketIdentifier("voxcloud", "service/lifecycle/update")
@JvmRecord
data class CloudBoundServiceLifecycleUpdatePacket(
    val service: NetworkId,
    val lifecycle: ServiceLifecycle,
) : CloudBoundPacket
