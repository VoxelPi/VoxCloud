package net.voxelpi.voxcloud.network.api.link.protocol

import kotlin.reflect.KClass

interface LinkPacketReceiver<T : LinkPacket> {

    fun <P : T> registerHandler(type: KClass<P>, handler: (P) -> Unit)
}
