package net.voxelpi.voxcloud.platform.api.player

import java.util.UUID

interface ServicePlayerService {

    /**
     * Returns the [ServicePlayer] with the given [uniqueId].
     */
    fun player(uniqueId: UUID): ServicePlayer?

    /**
     * Returns the [ServicePlayer] with the given [username].
     */
    fun player(username: String): ServicePlayer?
}
