package net.voxelpi.voxcloud.cloud.api.link.protocol

/**
 * Annotation to specify the identifier of a packet.
 */
@Target(AnnotationTarget.CLASS)
public annotation class PacketIdentifier(val namespace: String, val value: String)
