package net.voxelpi.voxcloud.cloud.user.storage

import com.google.gson.FieldNamingPolicy
import com.google.gson.GsonBuilder
import com.google.gson.JsonElement
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import net.kyori.adventure.key.Key
import net.voxelpi.mclib.api.profile.MinecraftIdentity
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityCategories
import net.voxelpi.voxcloud.cloud.api.entity.property.state.MutablePropertyMapState
import net.voxelpi.voxcloud.cloud.api.entity.state.CloudEntityState
import net.voxelpi.voxcloud.cloud.api.entity.state.MutableCloudEntityState
import net.voxelpi.voxcloud.cloud.api.entity.tag.state.MutableTagSetState
import net.voxelpi.voxcloud.cloud.api.player.PlayerProperties
import net.voxelpi.voxcloud.cloud.api.serialization.gson.registerVoxCloudTypeAdapters
import net.voxelpi.voxcloud.cloud.api.user.state.CloudUserState
import net.voxelpi.voxcloud.cloud.api.user.state.MutableCloudUserState
import net.voxelpi.voxcloud.cloud.api.vault.CloudVault
import net.voxelpi.voxcloud.cloud.user.profile.MinecraftProfileProviderImpl
import org.intellij.lang.annotations.Language
import java.sql.ResultSet
import java.sql.Types
import java.util.UUID
import kotlin.reflect.jvm.javaType
import kotlin.reflect.typeOf

class CloudUserDataStorage(
    private val vault: CloudVault,
) {

    private val gson = GsonBuilder().apply {
        registerVoxCloudTypeAdapters()
        setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES)
    }.create()

    /**
     * Initializes the storage.
     */
    suspend fun init() = withContext<Unit>(Dispatchers.IO) {
        vault.runAction { connection ->
            connection.createStatement().use { statement ->
                statement.executeUpdate(STATEMENT_CREATE_USERS_TABLE)
            }
        }
    }

    /**
     * Returns if a user with the given [uniqueId] exists in the vault.
     */
    suspend fun exists(uniqueId: UUID): Boolean {
        vault.runPreparedStatement(STATEMENT_SELECT_USER_WITH_UUID) { statement ->
            statement.setObject(1, uniqueId)

            val resultSet = statement.executeQuery()
            return resultSet.next()
        }
    }

    /**
     * Returns if a user with the given [username] exists in the vault.
     */
    suspend fun exists(username: String): Boolean {
        vault.runPreparedStatement(STATEMENT_SELECT_USER_WITH_NAME) { statement ->
            statement.setString(1, username)

            val resultSet = statement.executeQuery()
            return resultSet.next()
        }
    }

    suspend fun load(uniqueId: UUID): CloudUserState? {
        vault.runPreparedStatement(STATEMENT_SELECT_USER_WITH_UUID) { statement ->
            statement.setObject(1, uniqueId)
            
            val resultSet = statement.executeQuery()
            if (!resultSet.next()) {
                return null
            }

            return parseUserState(resultSet)
        }
    }

    suspend fun loadMultiple(uniqueIds: Collection<UUID>): List<CloudUserState> {
        return loadMultiple(STATEMENT_SELECT_MULTIPLE_USERS_WITH_UUID, uniqueIds)
    }

    suspend fun loadAllExcept(excludedIds: Collection<UUID>): List<CloudUserState> {
        return loadMultiple(STATEMENT_SELECT_ALL_USERS_EXCEPT_UUIDS, excludedIds)
    }

    private suspend fun loadMultiple(query: String, uniqueIds: Collection<UUID>): List<CloudUserState> {
        vault.runPreparedStatement(query) { statement ->
            val array = statement.connection.createArrayOf("UUID", uniqueIds.toTypedArray())
            statement.setArray(1, array)

            val resultSet = statement.executeQuery()
            val userDataList = mutableListOf<CloudUserState>()
            while (resultSet.next()) {
                userDataList.add(parseUserState(resultSet))
            }
            return userDataList
        }
    }

    suspend fun loadFromUsername(username: String): CloudUserState? {
        vault.runPreparedStatement(STATEMENT_SELECT_USER_WITH_NAME) { statement ->
            statement.setString(1, username)

            val resultSet = statement.executeQuery()
            if (!resultSet.next()) {
                return null
            }

            return parseUserState(resultSet)
        }
    }

    suspend fun loadFromDiscordId(discordId: Long): CloudUserState? {
        vault.runPreparedStatement(STATEMENT_SELECT_USER_WITH_DISCORD_ID) { statement ->
            statement.setLong(1, discordId)

            val resultSet = statement.executeQuery()
            if (!resultSet.next()) {
                return null
            }

            return parseUserState(resultSet)
        }
    }

    /**
     * Returns a list of all existing user identities stored in the vault.
     */
    suspend fun loadUserIdentities(): Collection<MinecraftIdentity> {
        val identities = mutableListOf<MinecraftIdentity>()
        vault.runPreparedStatement(STATEMENT_SELECT_ALL_USERNAMES) { statement ->
            val resultSet = statement.executeQuery()
            while (resultSet.next()) {
                val uniqueId = resultSet.getObject("profile_uuid") as UUID
                val username = resultSet.getString("profile_username")!!
                identities.add(MinecraftIdentity(uniqueId, username))
            }
        }
        return identities
    }

    /**
     * Saves the given [userState]
     */
    suspend fun save(userState: CloudEntityState) {
        val discordId = userState.properties[PlayerProperties.DISCORD_ID]
        val serializedPersistentData = userState.properties.toJson().apply {
            // Remove profile property, as that is saved separately.
            remove(PlayerProperties.MINECRAFT_PROFILE.key.toString())
            remove(PlayerProperties.DISCORD_ID.key.toString())
        }
        vault.runAction { connection ->
            val tagsArray = connection.createArrayOf("text", userState.tags.data.map(Key::asString).toTypedArray())

            val statement = connection.prepareStatement(STATEMENT_INSERT_USER)
            statement.setObject(1, userState.uniqueId)
            if (discordId != null) statement.setLong(2, discordId) else statement.setNull(2, Types.BIGINT)
            statement.setString(3, serializedPersistentData.toString())
            statement.setArray(4, tagsArray)
            if (discordId != null) statement.setLong(5, discordId) else statement.setNull(5, Types.BIGINT)
            statement.setString(6, serializedPersistentData.toString())
            statement.setArray(7, tagsArray)
            statement.executeUpdate()
        }
    }

    @Suppress("UNCHECKED_CAST")
    private fun parseUserState(resultSet: ResultSet): CloudUserState {
        // Get the id of the user.
        val profileSnapshot = MinecraftProfileProviderImpl.parseProfileFromResultSet(resultSet)
        val id = CloudId.Simple(profileSnapshot.profile.uniqueId, profileSnapshot.profile.username)

        // Get the discord
        val discordId = resultSet.getLong("discord_id").let { if (it == 0L) null else it }

        // Create the property map of the user.
        val properties = MutablePropertyMapState(gson.fromJson<MutableMap<Key, JsonElement>>(resultSet.getString("properties"), typeOf<MutableMap<Key, JsonElement>>().javaType)).apply {
            if (discordId != null) {
                this[PlayerProperties.MINECRAFT_PROFILE] = profileSnapshot.profile
                this[PlayerProperties.DISCORD_ID] = discordId
            }
        }

        // Create the tag set of the user.
        val tags = MutableTagSetState((resultSet.getArray("tags").array as Array<String>).map(Key::key).toMutableSet())

        // Create the entity state of the user.
        return MutableCloudUserState(MutableCloudEntityState(id, CloudEntityCategories.PLAYER, properties, tags), profileSnapshot)
    }

    @Suppress("ktlint:standard:max-line-length")
    companion object {
        @Language("PostgreSQL")
        private const val STATEMENT_CREATE_USERS_TABLE = """
            CREATE TABLE IF NOT EXISTS voxcloud.users (
                player_uuid UUID NOT NULL REFERENCES voxcloud.minecraft_profiles(profile_uuid) PRIMARY KEY,
                discord_id BIGINT DEFAULT NULL,
                properties JSON NOT NULL,
                tags TEXT[] NOT NULL
            )
            ;
        """.trimIndent()

        @Language("PostgreSQL")
        private const val STATEMENT_INSERT_USER = """
            INSERT INTO voxcloud.users (
                player_uuid,
                discord_id,
                properties,
                tags
            )
            VALUES (?, ?, ?::JSON, ?)
            ON CONFLICT (player_uuid) DO UPDATE SET discord_id=?, properties=?::JSON, tags=?
            ;
        """.trimIndent()

        @Language("PostgreSQL")
        private const val STATEMENT_SELECT_USER_WITH_NAME = """
            SELECT
                mp.profile_uuid,
                mp.profile_username,
                mp.profile_properties,
                extract(epoch FROM mp.fetched) as fetched,
                u.discord_id,
                u.properties,
                u.tags
            FROM voxcloud.users u
            JOIN voxcloud.minecraft_profiles mp ON mp.profile_uuid = u.player_uuid
            WHERE mp.profile_username = ?
            ;
        """.trimIndent()

        @Language("PostgreSQL")
        private const val STATEMENT_SELECT_USER_WITH_UUID = """
            SELECT
                mp.profile_uuid,
                mp.profile_username,
                mp.profile_properties,
                extract(epoch FROM mp.fetched) as fetched,
                u.discord_id,
                u.properties,
                u.tags
            FROM voxcloud.users u
            JOIN voxcloud.minecraft_profiles mp ON mp.profile_uuid = u.player_uuid
            WHERE player_uuid = ?
        ;
        """.trimIndent()

        @Language("PostgreSQL")
        private const val STATEMENT_SELECT_USER_WITH_DISCORD_ID = """
            SELECT
                mp.profile_uuid,
                mp.profile_username,
                mp.profile_properties,
                extract(epoch FROM mp.fetched) as fetched,
                u.discord_id,
                u.properties,
                u.tags
            FROM voxcloud.users u
            JOIN voxcloud.minecraft_profiles mp ON mp.profile_uuid = u.player_uuid
            WHERE discord_id = ?
            ;
        """.trimIndent()

        @Language("PostgreSQL")
        private const val STATEMENT_SELECT_ALL_USERNAMES = """
            SELECT
                mp.profile_uuid,
                mp.profile_username
            FROM voxcloud.users u
            JOIN voxcloud.minecraft_profiles mp ON mp.profile_uuid = u.player_uuid
            ;
        """.trimIndent()

        @Language("PostgreSQL")
        private const val STATEMENT_SELECT_MULTIPLE_USERS_WITH_UUID = """
            SELECT
                mp.profile_uuid,
                mp.profile_username,
                mp.profile_properties,
                extract(epoch FROM mp.fetched) as fetched,
                u.discord_id,
                u.properties,
                u.tags
            FROM voxcloud.users u
            JOIN voxcloud.minecraft_profiles mp ON mp.profile_uuid = u.player_uuid
            WHERE u.player_uuid = ANY (?)
            ;
        """.trimIndent()

        @Language("PostgreSQL")
        private const val STATEMENT_SELECT_ALL_USERS_EXCEPT_UUIDS = """
            SELECT
                mp.profile_uuid,
                mp.profile_username,
                mp.profile_properties,
                extract(epoch FROM mp.fetched) as fetched,
                u.discord_id,
                u.properties,
                u.tags
            FROM voxcloud.users u
            JOIN voxcloud.minecraft_profiles mp ON mp.profile_uuid = u.player_uuid
            WHERE u.player_uuid <> ALL (?)
            ;
        """.trimIndent()
    }
}
