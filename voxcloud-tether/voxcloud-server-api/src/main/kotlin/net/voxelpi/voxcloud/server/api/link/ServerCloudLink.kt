package net.voxelpi.voxcloud.server.api.link

import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.link.CloudLink
import net.voxelpi.voxcloud.cloud.api.link.protocol.serverbound.ServerBoundPacket
import kotlin.reflect.KClass

/**
 * A packet based communication link, that enables events to be broadcast between cloud nodes.
 */
public interface ServerCloudLink : CloudLink {

    /**
     * Registers a handler for server-bound packets of the given [type] that are send to this node.
     * The handler takes the packet and the id of the sending node.
     */
    public fun <P : ServerBoundPacket> registerHandler(type: KClass<P>, handler: (P, CloudId) -> Unit)
}

/**
 * Registers a handler for server-bound packets of the given type [P] that are send to this node.
 * The handler takes the packet and the id of the sending node.
 */
public inline fun <reified P : ServerBoundPacket> ServerCloudLink.registerHandler(noinline handler: (P, CloudId) -> Unit) {
    registerHandler(P::class, handler)
}
