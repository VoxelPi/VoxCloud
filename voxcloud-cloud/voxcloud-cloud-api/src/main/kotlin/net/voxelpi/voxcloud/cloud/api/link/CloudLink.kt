package net.voxelpi.voxcloud.cloud.api.link

import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.link.protocol.cloudbound.CloudBoundPacket
import net.voxelpi.voxcloud.cloud.api.link.protocol.controllerbound.ControllerBoundPacket
import net.voxelpi.voxcloud.cloud.api.link.protocol.proxybound.ProxyBoundPacket
import net.voxelpi.voxcloud.cloud.api.link.protocol.serverbound.ServerBoundPacket
import kotlin.reflect.KClass

public interface CloudLink {

    public fun sendPacketToCloud(packet: CloudBoundPacket): Result<Unit>

    public fun sendMessageToCloud(message: String)

    public fun sendPacketToController(packet: ControllerBoundPacket): Result<Unit>

    public fun sendMessageToController(message: String)

    public fun sendPacketToProxy(packet: ProxyBoundPacket): Result<Unit>

    public fun sendMessageToProxy(message: String)

    public fun sendPacketToServer(packet: ServerBoundPacket, server: CloudId): Result<Unit>

    public fun sendMessageToServer(message: String, server: CloudId)

    public fun sendPacketToServers(packet: ServerBoundPacket): Result<Unit>

    public fun sendMessageToServers(message: String)

    public fun <P : CloudBoundPacket> registerCloudHandler(type: KClass<P>, handler: (packet: P, sender: CloudId) -> Unit)
}
