package net.voxelpi.voxcloud.cloud.api.link

import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.link.protocol.cloudbound.CloudBoundPacket
import net.voxelpi.voxcloud.cloud.api.link.protocol.controllerbound.ControllerBoundPacket
import net.voxelpi.voxcloud.cloud.api.link.protocol.proxybound.ProxyBoundPacket
import net.voxelpi.voxcloud.cloud.api.link.protocol.serverbound.ServerBoundPacket
import kotlin.reflect.KClass

/**
 * A packet based communication link, that enables events to be broadcast between cloud nodes.
 */
public interface CloudLink {

    /**
     * Sends the given [packet] to all nodes in the cloud.
     * If [sendToSelf] is set, this includes the sending node itself, otherwise it is excluded.
     */
    public fun sendPacketToCloud(packet: CloudBoundPacket, sendToSelf: Boolean = false): Result<Unit>

    /**
     * Sends the given [message] to all nodes in the cloud, except the sending node itself.
     * If [sendToSelf] is set, this includes the sending node itself, otherwise it is excluded.
     */
    public fun sendMessageToCloud(message: String, sendToSelf: Boolean = false)

    /**
     * Sends the given [packet] to the cloud controller.
     */
    public fun sendPacketToController(packet: ControllerBoundPacket): Result<Unit>

    /**
     * Sends the given [message] to the cloud controller.
     */
    public fun sendMessageToController(message: String)

    /**
     * Sends the given [packet] to the cloud proxy.
     */
    public fun sendPacketToProxy(packet: ProxyBoundPacket): Result<Unit>

    /**
     * Sends the given [message] to the cloud proxy.
     */
    public fun sendMessageToProxy(message: String)

    /**
     * Sends the given [packet] to the given [server].
     */
    public fun sendPacketToServer(packet: ServerBoundPacket, server: CloudId): Result<Unit>

    /**
     * Sends the given [message] to the given [server].
     */
    public fun sendMessageToServer(message: String, server: CloudId)

    /**
     * Sends the given [packet] to all servers in the cloud.
     * If the sending node is a server, the packet is not send to the node itself.
     */
    public fun sendPacketToServers(packet: ServerBoundPacket): Result<Unit>

    /**
     * Sends the given [message] to all servers in the cloud.
     * If the sending node is a server, the packet is not send to the node itself.
     */
    public fun sendMessageToServers(message: String)

    /**
     * Registers a handler for cloud-bound packets of the given [type] that are send to this node.
     * The handler takes the packet and the id of the sending node.
     */
    public fun <P : CloudBoundPacket> registerCloudHandler(type: KClass<P>, handler: (packet: P, sender: CloudId) -> Unit)
}

/**
 * Registers a handler for cloud-bound packets of the given type [P] that are send to this node.
 * The handler takes the packet and the id of the sending node.
 */
public inline fun <reified P : CloudBoundPacket> CloudLink.registerCloudHandler(noinline handler: (packet: P, sender: CloudId) -> Unit) {
    registerCloudHandler(P::class, handler)
}
