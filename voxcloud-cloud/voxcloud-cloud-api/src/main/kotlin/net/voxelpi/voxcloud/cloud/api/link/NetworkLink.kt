package net.voxelpi.voxcloud.cloud.api.link

import net.voxelpi.voxcloud.cloud.api.NetworkId
import net.voxelpi.voxcloud.cloud.api.link.protocol.cloudbound.CloudBoundPacket
import net.voxelpi.voxcloud.cloud.api.link.protocol.proxybound.ProxyBoundPacket
import net.voxelpi.voxcloud.cloud.api.link.protocol.serverbound.ServerBoundPacket

interface NetworkLink {

    fun sendPacketToCloud(packet: CloudBoundPacket): Result<Unit>

    fun sendPacketToProxy(packet: ProxyBoundPacket): Result<Unit>

    fun sendPacketToServer(packet: ServerBoundPacket, server: NetworkId): Result<Unit>
}
