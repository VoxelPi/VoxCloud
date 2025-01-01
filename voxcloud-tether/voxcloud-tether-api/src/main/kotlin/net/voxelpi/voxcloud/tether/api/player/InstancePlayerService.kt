package net.voxelpi.voxcloud.tether.api.player

import java.util.UUID

interface InstancePlayerService {

    /**
     * Returns the [InstancePlayer] with the given [uniqueId].
     */
    fun player(uniqueId: UUID): InstancePlayer?

    /**
     * Returns the [InstancePlayer] with the given [username].
     */
    fun player(username: String): InstancePlayer?
}
