package net.voxelpi.voxcloud.cloud.user.profile

import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import net.voxelpi.mclib.api.profile.MinecraftIdentity
import net.voxelpi.mclib.api.profile.MinecraftProfile
import net.voxelpi.mclib.api.profile.MinecraftProfileProperty
import net.voxelpi.mclib.api.profile.MinecraftProfileSnapshot
import net.voxelpi.voxcloud.cloud.api.user.profile.MinecraftProfileProvider
import net.voxelpi.voxcloud.cloud.api.vault.CloudVault
import net.voxelpi.voxcloud.cloud.util.MojangAPI
import org.intellij.lang.annotations.Language
import java.sql.ResultSet
import java.time.Instant
import java.util.UUID
import kotlin.reflect.javaType
import kotlin.reflect.typeOf

@OptIn(ExperimentalStdlibApi::class)
class MinecraftProfileProviderImpl(
    private val vault: CloudVault,
    private val onlinePlayerProvider: OnlinePlayerMinecraftProfileProvider? = null,
) : MinecraftProfileProvider {

    private val gson = Gson()

    suspend fun createTables() = withContext(Dispatchers.IO) {
        vault.runAction { connection ->
            connection.createStatement().use { statement ->
                statement.executeUpdate(STATEMENT_CREATE_TABLE)
            }
        }
    }

    suspend fun saveProfileSnapshot(profileSnapshot: MinecraftProfileSnapshot) {
        val profile = profileSnapshot.profile
        val serializedProperties = gson.toJson(profile.properties)

        vault.runPreparedStatement(STATEMENT_INSERT_PROFILE) { statement ->
            statement.setObject(1, profile.uniqueId)
            statement.setString(2, profile.username)
            statement.setString(3, serializedProperties)
            statement.setLong(4, profileSnapshot.fetched.epochSecond)
            statement.setString(5, profileSnapshot.profile.username)
            statement.setString(6, serializedProperties)
            statement.setLong(7, profileSnapshot.fetched.epochSecond)
            statement.execute()
        }
    }

    override suspend fun identity(username: String, lookupStrategy: MinecraftProfileProvider.LookupStrategy): MinecraftIdentity? {
        return profile(username, lookupStrategy)?.profile?.let { MinecraftIdentity(it.uniqueId, it.username) }
    }

    override suspend fun identity(uniqueId: UUID, lookupStrategy: MinecraftProfileProvider.LookupStrategy): MinecraftIdentity? {
        return profile(uniqueId, lookupStrategy)?.profile?.let { MinecraftIdentity(it.uniqueId, it.username) }
    }

    override suspend fun profile(username: String, lookupStrategy: MinecraftProfileProvider.LookupStrategy): MinecraftProfileSnapshot? {
        // Try to use online player provider to find the profile.
        onlinePlayerProvider?.minecraftProfileSnapshot(username)?.let { return it }

        // Try to use the cache to find the profile.
        if (lookupStrategy.allowsVault) {
            vault.runPreparedStatement(STATEMENT_SELECT_PROFILE_WITH_NAME) { statement ->
                statement.setString(1, username)

                val resultSet = statement.executeQuery()
                if (resultSet.next()) {
                    return parseProfileFromResultSet(resultSet)
                }
            }
        }

        // Try to use mojang api to find the profile.
        if (lookupStrategy.allowsMojangApi) {
            val profileSnapshot = MojangAPI.minecraftProfileFromUsername(username).getOrThrow()
            if (profileSnapshot != null) {
                saveProfileSnapshot(profileSnapshot)
            }
            return profileSnapshot
        }

        // The profile couldn't be found.
        return null
    }

    override suspend fun profile(uniqueId: UUID, lookupStrategy: MinecraftProfileProvider.LookupStrategy): MinecraftProfileSnapshot? {
        // Try to use online player provider to find the profile.
        onlinePlayerProvider?.minecraftProfileSnapshot(uniqueId)?.let { return it }

        // Try to use the cache to find the profile.
        if (lookupStrategy.allowsVault) {
            vault.runPreparedStatement(STATEMENT_SELECT_PROFILE_WITH_UUID) { statement ->
                statement.setObject(1, uniqueId)

                val resultSet = statement.executeQuery()
                if (resultSet.next()) {
                    return parseProfileFromResultSet(resultSet)
                }
            }
        }

        // Try to use mojang api to find the profile.
        if (lookupStrategy.allowsMojangApi) {
            val profileSnapshot = MojangAPI.minecraftProfileFromUniqueId(uniqueId).getOrThrow()
            if (profileSnapshot != null) {
                saveProfileSnapshot(profileSnapshot)
            }
            return profileSnapshot
        }

        // The profile couldn't be found.
        return null
    }

    override suspend fun uniqueIdFromName(username: String, lookupStrategy: MinecraftProfileProvider.LookupStrategy): UUID? {
        // Try to use online player provider to find the profile.
        onlinePlayerProvider?.uniqueIdFromUsername(username)?.let { return it }

        // Try to use the cache to find the profile.
        if (lookupStrategy.allowsVault) {
            vault.runPreparedStatement(STATEMENT_SELECT_UUID_WITH_NAME) { statement ->
                statement.setString(1, username)

                val resultSet = statement.executeQuery()
                if (resultSet.next()) {
                    return resultSet.getObject("profile_uuid") as UUID
                }
            }
        }

        // Try to use mojang api to find the profile.
        if (lookupStrategy.allowsMojangApi) {
            return MojangAPI.uniqueIdFromUsername(username).getOrThrow()?.uniqueId
        }

        // The profile couldn't be found.
        return null
    }

    /**
     * A provider that uses online players to fetch minecraft profiles.
     */
    interface OnlinePlayerMinecraftProfileProvider {

        /**
         * Gets the profile of the player with the given [username].
         */
        fun minecraftProfileSnapshot(username: String): MinecraftProfileSnapshot?

        /**
         * Gets the profile of the player with the given [uniqueId].
         */
        fun minecraftProfileSnapshot(uniqueId: UUID): MinecraftProfileSnapshot?

        /**
         * Gets the uniqueId of the player with the given [username].
         */
        fun uniqueIdFromUsername(username: String): UUID?
    }

    @Suppress("ktlint:standard:max-line-length")
    companion object {
        @Language("PostgreSQL")
        private const val STATEMENT_CREATE_TABLE = """
            CREATE TABLE IF NOT EXISTS voxcloud.minecraft_profiles (
                profile_uuid UUID NOT NULL PRIMARY KEY,
                profile_username VARCHAR(16) NOT NULL,
                profile_properties JSON NOT NULL,
                fetched TIMESTAMP NOT NULL
            )
            ;
        """.trimIndent()

        @Language("PostgreSQL")
        private const val STATEMENT_INSERT_PROFILE = """
            INSERT INTO voxcloud.minecraft_profiles (
                profile_uuid,
                profile_username,
                profile_properties,
                fetched
            )
            VALUES (?, ?, ?::json, to_timestamp(?))
            ON CONFLICT (profile_uuid) DO UPDATE SET profile_username=?, profile_properties=?::json, fetched=to_timestamp(?)
            ;
        """.trimIndent()

        @Language("PostgreSQL")
        private const val STATEMENT_SELECT_PROFILE_WITH_UUID = """
            SELECT
                profile_uuid, 
                profile_username, 
                profile_properties, 
                extract(epoch FROM fetched) as fetched 
            FROM voxcloud.minecraft_profiles
            WHERE profile_uuid=?
            ;
        """.trimIndent()

        @Language("PostgreSQL")
        private const val STATEMENT_SELECT_PROFILE_WITH_NAME = """
            SELECT
                profile_uuid,
                profile_username,
                profile_properties,
                extract(epoch FROM fetched) as fetched
            FROM voxcloud.minecraft_profiles
            WHERE profile_username=?
            ORDER BY fetched DESC
            LIMIT 1
            ;
        """.trimIndent()

        @Language("PostgreSQL")
        private const val STATEMENT_SELECT_UUID_WITH_NAME = """
            SELECT profile_uuid
            FROM voxcloud.minecraft_profiles
            WHERE profile_username=?
            ORDER BY fetched DESC
            LIMIT 1
            ;
        """.trimIndent()

        fun parseProfileFromResultSet(resultSet: ResultSet): MinecraftProfileSnapshot {
            val uniqueId = resultSet.getObject("profile_uuid") as UUID
            val username = resultSet.getString("profile_username")
            val properties: List<MinecraftProfileProperty> = Gson().fromJson(
                resultSet.getString("profile_properties"),
                typeOf<List<MinecraftProfileProperty>>().javaType,
            )
            val fetched = Instant.ofEpochSecond(resultSet.getLong("fetched"))
            return MinecraftProfileSnapshot(MinecraftProfile(uniqueId, username, properties), fetched)
        }
    }
}
