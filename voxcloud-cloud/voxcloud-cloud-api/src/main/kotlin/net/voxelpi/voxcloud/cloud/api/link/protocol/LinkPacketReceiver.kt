package net.voxelpi.voxcloud.cloud.api.link.protocol

import kotlin.reflect.KClass

public interface LinkPacketReceiver<T : LinkPacket> {

    public fun <P : T> registerHandler(type: KClass<P>, handler: (P) -> Unit)
}
