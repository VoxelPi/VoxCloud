package net.voxelpi.voxcloud.tether.api.player

import java.util.UUID

public interface InstancePlayerService {

    /**
     * Returns the [InstancePlayer] with the given [uniqueId].
     */
    public fun player(uniqueId: UUID): InstancePlayer?

    /**
     * Returns the [InstancePlayer] with the given [username].
     */
    public fun player(username: String): InstancePlayer?

    /**
     * Returns all players that are currently on the instance.
     */
    public fun players(): Collection<InstancePlayer>
}
