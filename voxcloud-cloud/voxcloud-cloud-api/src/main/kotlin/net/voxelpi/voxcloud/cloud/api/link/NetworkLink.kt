package net.voxelpi.voxcloud.cloud.api.link

import net.voxelpi.voxcloud.cloud.api.NetworkId
import net.voxelpi.voxcloud.cloud.api.link.protocol.cloudbound.CloudBoundPacket
import net.voxelpi.voxcloud.cloud.api.link.protocol.proxybound.ProxyBoundPacket
import net.voxelpi.voxcloud.cloud.api.link.protocol.serverbound.ServerBoundPacket

public interface NetworkLink {

    public fun sendPacketToCloud(packet: CloudBoundPacket): Result<Unit>

    public fun sendPacketToProxy(packet: ProxyBoundPacket): Result<Unit>

    public fun sendPacketToServer(packet: ServerBoundPacket, server: NetworkId): Result<Unit>
}
