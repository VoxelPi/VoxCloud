package net.voxelpi.voxcloud.cloud.api.link.protocol

import net.voxelpi.voxcloud.cloud.api.CloudId
import kotlin.reflect.KClass

public interface LinkPacketReceiver<T : LinkPacket> {

    public fun <P : T> registerHandler(type: KClass<P>, handler: (packet: P, sender: CloudId) -> Unit)
}
