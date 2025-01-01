package net.voxelpi.voxcloud.cloud.api.link.protocol

/**
 * Annotation to specify the identifier of a packet.
 */
@Target(AnnotationTarget.CLASS)
annotation class PacketIdentifier(val namespace: String, val value: String)
