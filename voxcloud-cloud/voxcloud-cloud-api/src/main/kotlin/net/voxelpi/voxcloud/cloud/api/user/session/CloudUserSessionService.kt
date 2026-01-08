package net.voxelpi.voxcloud.cloud.api.user.session

import net.voxelpi.voxcloud.cloud.api.user.AsyncCloudUser
import java.time.Duration
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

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
    public suspend fun sessions(user: AsyncCloudUser): Iterable<CloudUserSession>

    /**
     * Returns the first session of the given user.
     *
     * @param user the user of which the sessions should be returned
     *
     * @return the first session of the given user.
     */
    public suspend fun firstSession(user: AsyncCloudUser): CloudUserSession

    /**
     * Returns the most recent session of the given user.
     *
     * @param user the user of which the sessions should be returned
     *
     * @return the most recent session of the given user.
     */
    public suspend fun lastSession(user: AsyncCloudUser): CloudUserSession

    /**
     * Returns the first time the user was online.
     *
     * @param user the user.
     *
     * @return the first time the user was online.
     */
    public suspend fun firstOnline(user: AsyncCloudUser): Instant

    /**
     * Returns the first time the user was online.
     *
     * @param user the user.
     *
     * @return the first time the user was online.
     */
    public suspend fun formattedFirstOnline(user: AsyncCloudUser): String {
        val firstOnline = firstOnline(user)
        val dateFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss")
        return dateFormatter.format(LocalDateTime.ofInstant(firstOnline, ZoneOffset.systemDefault()))
    }

    /**
     * Returns the most recent time the user was online.
     *
     * @param user the user.
     *
     * @return the most recent time the user was online.
     */
    public suspend fun lastOnline(user: AsyncCloudUser): Instant

    /**
     * Returns the most recent time the user was online.
     *
     * @param user the user.
     *
     * @return the most recent time the user was online.
     */
    public suspend fun formattedLastOnline(user: AsyncCloudUser): String {
        val firstOnline = lastOnline(user)
        val dateFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss")
        return dateFormatter.format(LocalDateTime.ofInstant(firstOnline, ZoneOffset.systemDefault()))
    }

    /**
     * Returns the accumulated play time of the user.
     *
     * @param user the user of which the play time should be returned.
     *
     * @return the accumulated play time of the user.
     */
    public suspend fun playTime(user: AsyncCloudUser): Duration

    /**
     * Returns the accumulated play time of the user.
     *
     * @param user the user of which the play time should be returned.
     *
     * @return the accumulated play time of the user.
     */
    public suspend fun formattedPlayTime(user: AsyncCloudUser): String {
        val playTime = playTime(user)
        return "%d:%02d:%02d".format(playTime.toHours(), playTime.toMinutesPart(), playTime.toSecondsPart())
    }
}
