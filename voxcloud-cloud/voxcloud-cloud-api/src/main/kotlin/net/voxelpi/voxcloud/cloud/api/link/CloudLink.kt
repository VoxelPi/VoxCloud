package net.voxelpi.voxcloud.cloud.api.link

import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.link.protocol.LinkPacketReceiver
import net.voxelpi.voxcloud.cloud.api.link.protocol.broadcast.BroadcastPacket
import net.voxelpi.voxcloud.cloud.api.link.protocol.controllerbound.ControllerBoundPacket
import net.voxelpi.voxcloud.cloud.api.link.protocol.proxybound.ProxyBoundPacket
import net.voxelpi.voxcloud.cloud.api.link.protocol.serverbound.ServerBoundPacket

public interface CloudLink {

    public fun sendPacketToCloud(packet: ControllerBoundPacket): Result<Unit>

    public fun sendPacketToProxy(packet: ProxyBoundPacket): Result<Unit>

    public fun sendPacketToServer(packet: ServerBoundPacket, server: CloudId): Result<Unit>
}
