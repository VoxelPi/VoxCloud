package net.voxelpi.voxcloud.controller.instance.server

import org.spongepowered.configurate.objectmapping.ConfigSerializable

/**
 * Manages the ports that may be used by servers.
 */
class ServerPortAllocator(
    portRanges: Collection<PortRange>,
) {
    private val allocatedPorts = sortedSetOf<Int>()
    private val freePorts = sortedSetOf(*portRanges.map(PortRange::values).flatten().toTypedArray())

    /**
     * Returns an unused port that can be used for a server.
     * If no ports are available, null is returned.
     */
    @Synchronized
    fun allocatePort(): Int? {
        // Check that there are available ports.
        if (freePorts.isEmpty()) {
            return null
        }

        // Allocate a port
        val port = freePorts.removeFirst()
        allocatedPorts.add(port)
        return port
    }

    /**
     * Marks a previously allocated port to be available again.
     * @param port The port that should be made available again.
     */
    @Synchronized
    fun freePort(port: Int) {
        // Check that the port is truly allocated.
        if (port !in allocatedPorts) {
            return
        }

        // Free the port.
        allocatedPorts.remove(port)
        freePorts.add(port)
    }

    /**
     * A range of ports that may be used by servers.
     * @property from The starting port of the range.
     * @property to The (inclusive) ending port of the range.
     */
    @ConfigSerializable
    @JvmRecord
    data class PortRange(val from: Int, val to: Int) {

        fun values(): IntRange = IntRange(from, to)
    }
}
