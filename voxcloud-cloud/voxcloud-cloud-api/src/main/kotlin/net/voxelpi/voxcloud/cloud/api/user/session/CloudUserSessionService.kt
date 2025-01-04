package net.voxelpi.voxcloud.cloud.api.user.session

import net.voxelpi.voxcloud.cloud.api.user.CloudUser
import java.time.Duration
import java.time.Instant

/**
 * Manages sessions of users.
 */
public interface CloudUserSessionService {

    /**
     * Returns a list of all sessions of the given user.
     *
     * @param user the user of which the sessions should be returned
     *
     * @return a list of all sessions of the given user.
     */
    public suspend fun sessions(user: CloudUser): Iterable<CloudUserSession>

    /**
     * Returns the first session of the given user.
     *
     * @param user the user of which the sessions should be returned
     *
     * @return the first session of the given user.
     */
    public suspend fun firstSession(user: CloudUser): CloudUserSession

    /**
     * Returns the most recent session of the given user.
     *
     * @param user the user of which the sessions should be returned
     *
     * @return the most recent session of the given user.
     */
    public suspend fun lastSession(user: CloudUser): CloudUserSession

    /**
     * Returns the first time the user was online.
     *
     * @param user the user.
     *
     * @return the first time the user was online.
     */
    public suspend fun firstOnline(user: CloudUser): Instant

    /**
     * Returns the most recent time the user was online.
     *
     * @param user the user.
     *
     * @return the most recent time the user was online.
     */
    public suspend fun lastOnline(user: CloudUser): Instant

    /**
     * Returns the accumulated play time of the user.
     *
     * @param user the user of which the play time should be returned.
     *
     * @return the accumulated play time of the user.
     */
    public suspend fun playTime(user: CloudUser): Duration
}
