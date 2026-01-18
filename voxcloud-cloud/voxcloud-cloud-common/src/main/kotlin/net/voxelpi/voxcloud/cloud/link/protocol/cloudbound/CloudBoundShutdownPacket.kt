package net.voxelpi.voxcloud.cloud.link.protocol.cloudbound

import net.voxelpi.voxcloud.cloud.api.link.protocol.PacketIdentifier
import net.voxelpi.voxcloud.cloud.api.link.protocol.cloudbound.CloudBoundPacket

/**
 * Send when the controller shuts down.
 */
@PacketIdentifier("voxcloud", "shutdown")
@JvmRecord
data class CloudBoundShutdownPacket(val reason: String) : CloudBoundPacket
