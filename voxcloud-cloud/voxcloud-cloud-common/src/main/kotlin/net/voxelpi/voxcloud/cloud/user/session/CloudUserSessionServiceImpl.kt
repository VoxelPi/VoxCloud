package net.voxelpi.voxcloud.cloud.user.session

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import net.voxelpi.voxcloud.cloud.api.user.AsyncCloudUser
import net.voxelpi.voxcloud.cloud.api.user.session.CloudUserSession
import net.voxelpi.voxcloud.cloud.api.user.session.CloudUserSessionService
import net.voxelpi.voxcloud.cloud.api.vault.CloudVault
import org.intellij.lang.annotations.Language
import java.net.InetAddress
import java.sql.ResultSet
import java.sql.Timestamp
import java.time.Duration
import java.time.Instant
import java.util.Calendar
import java.util.TimeZone
import java.util.UUID

class CloudUserSessionServiceImpl(
    private val vault: CloudVault,
) : CloudUserSessionService {

    private var activeUserSessionProvider: ActiveUserSessionProvider = ActiveUserSessionProvider.None

    fun registerActiveUserSessionProvider(activeUserSessionProvider: ActiveUserSessionProvider) {
        this.activeUserSessionProvider = activeUserSessionProvider
    }

    suspend fun createTables() = withContext<Unit>(Dispatchers.IO) {
        vault.dataSource.connection?.use { connection ->
            connection.createStatement().use { statement ->
                statement.executeUpdate(STATEMENT_CREATE_TABLE)
            }
        }
    }

    override suspend fun sessions(user: AsyncCloudUser): Iterable<CloudUserSession> {
        val sessions = mutableListOf<CloudUserSession>()

        // Get all recorded sessions from the database.
        vault.runAction { connection ->
            connection.prepareStatement(STATEMENT_SELECT_ALL_SESSIONS_OF_USER).use { statement ->
                statement.setObject(1, user.uniqueId)

                val resultSet = statement.executeQuery()
                while (resultSet.next()) {
                    sessions.add(parseRecordedSession(resultSet))
                }
            }
        }

        // Add the active session if the player is currently online.
        activeUserSessionProvider.activeSession(user)?.let { session -> sessions.add(session) }

        // Return sessions
        return sessions
    }

    override suspend fun firstSession(user: AsyncCloudUser): CloudUserSession {
        // First try to get the first recorded session of the user.
        firstRecordedSession(user.uniqueId)?.let { return it }

        // If this failed, get the active session if the player is currently online.
        activeUserSessionProvider.activeSession(user)?.let { return it }

        // Throw an exception, because a cloud user should always have at least one session.
        throw IllegalStateException("Unable to fetch first session of user ${user.name} ${user.uniqueId}")
    }

    suspend fun firstRecordedSession(uniqueId: UUID): CloudUserSession.Recorded? {
        // Try to get the first recorded session of the user.
        vault.runPreparedStatement(STATEMENT_SELECT_FIRST_SESSION_OF_USER) { statement ->
            statement.setObject(1, uniqueId)

            val resultSet = statement.executeQuery()
            if (resultSet.next()) {
                return parseRecordedSession(resultSet)
            }
        }

        // No recorded session found.
        return null
    }

    override suspend fun lastSession(user: AsyncCloudUser): CloudUserSession {
        // Get the active session if the player is currently online.
        activeUserSessionProvider.activeSession(user)?.let { return it }

        // If this failed, get the last recorded session of the user.
        lastRecordedSession(user.uniqueId)?.let { return it }

        throw IllegalStateException("Unable to fetch last session of user ${user.name} ${user.uniqueId}")
    }

    suspend fun lastRecordedSession(uniqueId: UUID): CloudUserSession.Recorded? {
        // Try to get the last recorded session of the user.
        vault.runPreparedStatement(STATEMENT_SELECT_LAST_SESSION_OF_USER) { statement ->
            statement.setObject(1, uniqueId)

            val resultSet = statement.executeQuery()
            if (resultSet.next()) {
                return parseRecordedSession(resultSet)
            }
        }

        // No recorded session found.
        return null
    }

    override suspend fun firstOnline(user: AsyncCloudUser): Instant {
        return firstSession(user).begin
    }

    suspend fun firstRecordedOnline(uniqueId: UUID): Instant? {
        return firstRecordedSession(uniqueId)?.begin
    }

    override suspend fun lastOnline(user: AsyncCloudUser): Instant {
        return when (val lastSession = lastSession(user)) {
            is CloudUserSession.Recorded -> lastSession.end
            is CloudUserSession.Active -> Instant.now()
        }
    }

    suspend fun lastRecordedOnline(uniqueId: UUID): Instant? {
        return lastRecordedSession(uniqueId)?.end
    }

    override suspend fun playTime(user: AsyncCloudUser): Duration {
        // Get the total playtime of all recorded user sessions of the user.
        val recordedPlaytime = recordedPlayTime(user.uniqueId)

        // Get the playtime of the active user session, if the user is currently online.
        val activePlayTime = activeUserSessionProvider.activeSession(user)?.duration ?: Duration.ZERO

        // Return the sum of recorded and active playtime.
        return recordedPlaytime + activePlayTime
    }

    suspend fun recordedPlayTime(uniqueId: UUID): Duration {
        // Get the total playtime of all recorded user sessions of the user.
        vault.runPreparedStatement(STATEMENT_SELECT_PLAY_TIME_OF_USER) { statement ->
            statement.setObject(1, uniqueId)

            val resultSet = statement.executeQuery()
            if (resultSet.next()) {
                return Duration.ofSeconds(resultSet.getLong("play_time"))
            }
        }

        // Return Duration.ZERO if the player has no recorded sessions.
        return Duration.ZERO
    }

    /**
     * Stores the given [session] for the user with the given [uniqueId].
     */
    suspend fun storeActiveSession(uniqueId: UUID, session: CloudUserSession.Active) {
        vault.runPreparedStatement(STATEMENT_INSERT_SESSION) { statement ->
            statement.setObject(1, uniqueId)
            statement.setTimestamp(2, Timestamp.from(session.begin), utcTimezone)
            statement.setTimestamp(3, Timestamp.from(Instant.now()), utcTimezone)
            statement.setString(4, session.remoteAddress.hostAddress)
            statement.executeUpdate()
        }
    }

    /**
     * Parses a [CloudUserSession.Recorded] from a sql result.
     */
    private fun parseRecordedSession(resultSet: ResultSet): CloudUserSession.Recorded {
        val id = resultSet.getLong("session_id")
        val begin = resultSet.getTimestamp("session_begin", utcTimezone).toInstant()
        val end = resultSet.getTimestamp("session_end", utcTimezone).toInstant()
        val remoteAddress = InetAddress.getByName(resultSet.getString("player_remote_address"))

        return CloudUserSession.Recorded(id, begin, end, remoteAddress)
    }

    /**
     * Provides the [CloudUserSession.Active] of a currently online player.
     */
    interface ActiveUserSessionProvider {

        /**
         * Returns the active session of the player corresponding to the given [user].
         */
        suspend fun activeSession(user: AsyncCloudUser): CloudUserSession.Active?

        data object None : ActiveUserSessionProvider {

            override suspend fun activeSession(user: AsyncCloudUser): CloudUserSession.Active? {
                return null
            }
        }
    }

    @Suppress("ktlint:standard:max-line-length")
    companion object {
        private val utcTimezone = Calendar.getInstance(TimeZone.getTimeZone("UTC"))

        @Language("PostgreSQL")
        private const val STATEMENT_CREATE_TABLE = """
            CREATE TABLE IF NOT EXISTS voxcloud.users_sessions (
                session_id SERIAL NOT NULL PRIMARY KEY, 
                player_uuid UUID NOT NULL REFERENCES voxcloud.users(player_uuid), 
                session_begin TIMESTAMP NOT NULL, 
                session_end TIMESTAMP NOT NULL,
                player_remote_address INET NOT NULL
            );
        """.trimIndent()

        @Language("PostgreSQL")
        const val STATEMENT_INSERT_SESSION = """
            INSERT INTO voxcloud.users_sessions (player_uuid, session_begin, session_end, player_remote_address) VALUES (?, ?, ?, ?::INET);
        """.trimIndent()

        @Language("PostgreSQL")
        const val STATEMENT_SELECT_ALL_SESSIONS_OF_USER = """
            SELECT 
                session_id, 
                session_begin as session_begin, 
                session_end as session_end, 
                player_remote_address 
            FROM voxcloud.users_sessions 
            WHERE player_uuid=? 
            ORDER BY session_begin
            ;
        """.trimIndent()

        @Language("PostgreSQL")
        const val STATEMENT_SELECT_FIRST_SESSION_OF_USER = """
            SELECT 
                session_id, 
                session_begin as session_begin, 
                session_end as session_end, 
                player_remote_address 
            FROM voxcloud.users_sessions 
            WHERE player_uuid=? 
            ORDER BY session_begin
            LIMIT 1
            ;
        """.trimIndent()

        @Language("PostgreSQL")
        const val STATEMENT_SELECT_LAST_SESSION_OF_USER = """
            SELECT 
                session_id, 
                session_begin as session_begin, 
                session_end as session_end, 
                player_remote_address 
            FROM voxcloud.users_sessions 
            WHERE player_uuid=? 
            ORDER BY session_begin 
            DESC LIMIT 1
            ;
        """.trimIndent()

        @Language("PostgreSQL")
        const val STATEMENT_SELECT_PLAY_TIME_OF_USER = """
            SELECT 
                SUM(extract(EPOCH FROM session_end - session_begin)) as play_time 
            FROM voxcloud.users_sessions 
            WHERE player_uuid=?
            ;
        """.trimIndent()
    }
}
