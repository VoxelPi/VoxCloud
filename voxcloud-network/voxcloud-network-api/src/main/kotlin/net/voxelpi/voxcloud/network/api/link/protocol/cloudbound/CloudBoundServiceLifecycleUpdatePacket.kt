package net.voxelpi.voxcloud.network.api.link.protocol.cloudbound

import net.voxelpi.voxcloud.network.api.link.protocol.PacketIdentifier
import net.voxelpi.voxcloud.network.api.service.NetworkServiceId
import net.voxelpi.voxcloud.network.api.service.ServiceLifecycle

@PacketIdentifier("voxcloud", "service/lifecycle/update")
@JvmRecord
data class CloudBoundServiceLifecycleUpdatePacket(
    val service: NetworkServiceId,
    val lifecycle: ServiceLifecycle,
) : CloudBoundPacket
