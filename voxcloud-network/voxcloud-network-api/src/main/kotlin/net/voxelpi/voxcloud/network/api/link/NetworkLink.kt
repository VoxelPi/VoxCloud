package net.voxelpi.voxcloud.network.api.link

import net.voxelpi.voxcloud.network.api.link.protocol.cloudbound.CloudBoundPacket
import net.voxelpi.voxcloud.network.api.link.protocol.proxybound.ProxyBoundPacket
import net.voxelpi.voxcloud.network.api.link.protocol.serverbound.ServerBoundPacket
import net.voxelpi.voxcloud.network.api.service.NetworkServiceId

interface NetworkLink {

    fun sendPacketToCloud(packet: CloudBoundPacket): Result<Unit>

    fun sendPacketToProxy(packet: ProxyBoundPacket): Result<Unit>

    fun sendPacketToServer(packet: ServerBoundPacket, server: NetworkServiceId): Result<Unit>
}
