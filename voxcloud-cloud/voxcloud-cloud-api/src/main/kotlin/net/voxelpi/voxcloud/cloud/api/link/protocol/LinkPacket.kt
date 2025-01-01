package net.voxelpi.voxcloud.cloud.api.link.protocol

import net.kyori.adventure.key.Key
import kotlin.reflect.KClass
import kotlin.reflect.full.findAnnotation

/**
 * A packet that is sent over the network link.
 */
public interface LinkPacket {

    public companion object {

        /**
         * Returns the packet identifier from the given [packetClass].
         */
        public fun packetIdentifier(packetClass: KClass<out LinkPacket>): Key {
            val annotation = packetClass.findAnnotation<PacketIdentifier>()
            require(annotation != null) { "The given packet class is missing the PacketIdentifier annotation (${packetClass}).)" }
            return Key.key(annotation.namespace, annotation.value)
        }

        /**
         * Returns the packet identifier from the given packet class.
         */
        public inline fun <reified T : LinkPacket> packetIdentifier(): Key {
            return packetIdentifier(T::class)
        }
    }
}
