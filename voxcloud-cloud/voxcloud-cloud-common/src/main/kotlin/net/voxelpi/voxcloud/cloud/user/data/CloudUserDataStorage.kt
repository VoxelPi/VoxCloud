package net.voxelpi.voxcloud.cloud.user.data

import com.google.gson.FieldNamingPolicy
import com.google.gson.GsonBuilder
import com.google.gson.JsonElement
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import net.kyori.adventure.key.Key
import net.voxelpi.mclib.api.profile.MinecraftIdentity
import net.voxelpi.voxcloud.cloud.api.serialization.gson.registerVoxCloudTypeAdapters
import net.voxelpi.voxcloud.cloud.api.storage.property.state.MutablePropertyMapState
import net.voxelpi.voxcloud.cloud.api.storage.tag.state.MutableTagSetState
import net.voxelpi.voxcloud.cloud.api.user.data.CloudUserData
import net.voxelpi.voxcloud.cloud.api.user.data.MutableCloudUserData
import net.voxelpi.voxcloud.cloud.api.user.profile.MinecraftProfileProvider
import net.voxelpi.voxcloud.cloud.api.vault.CloudVault
import org.intellij.lang.annotations.Language
import java.sql.ResultSet
import java.sql.Types
import java.util.UUID
import kotlin.reflect.jvm.javaType
import kotlin.reflect.typeOf

class CloudUserDataStorage(
    private val vault: CloudVault,
    private val minecraftProfileProvider: MinecraftProfileProvider,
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

    suspend fun exists(uniqueId: UUID): Boolean {
        return vault.runPreparedStatement(STATEMENT_SELECT_USER_WITH_UUID) { statement ->
            statement.setObject(1, uniqueId)
            statement.executeQuery()

            val resultSet = statement.executeQuery()
            return@runPreparedStatement resultSet.next()
        }
    }

    suspend fun exists(username: String): Boolean {
        return vault.runPreparedStatement(STATEMENT_SELECT_USER_WITH_NAME) { statement ->
            statement.setString(1, username)
            statement.executeQuery()

            val resultSet = statement.executeQuery()
            return@runPreparedStatement resultSet.next()
        }
    }

    suspend fun load(uniqueId: UUID): CloudUserData? {
        return vault.runPreparedStatement(STATEMENT_SELECT_USER_WITH_UUID) { statement ->
            statement.setObject(1, uniqueId)
            statement.executeQuery()

            val resultSet = statement.resultSet
            if (!resultSet.next()) {
                return@runPreparedStatement null
            }

            parseUserData(resultSet)
        }
    }

    suspend fun load(uniqueIds: Collection<UUID>): List<CloudUserData> {
        val userDataList = mutableListOf<MutableCloudUserData>()
        vault.runPreparedStatement(STATEMENT_SELECT_MULTIPLE_USERS_WITH_UUID) { statement ->
            val array = statement.connection.createArrayOf("UUID", uniqueIds.toTypedArray())
            statement.setArray(1, array)
            statement.executeQuery()

            val resultSet = statement.executeQuery()
            while (resultSet.next()) {
                userDataList.add(parseUserData(resultSet))
            }
        }
        return userDataList
    }

    suspend fun load(username: String): CloudUserData? {
        return vault.runPreparedStatement(STATEMENT_SELECT_USER_WITH_NAME) { statement ->
            statement.setString(1, username)
            statement.executeQuery()

            val resultSet = statement.resultSet
            if (!resultSet.next()) {
                return@runPreparedStatement null
            }

            parseUserData(resultSet)
        }
    }

    suspend fun loadUserIdentities(): Collection<MinecraftIdentity> {
        val identities = mutableListOf<MinecraftIdentity>()
        vault.runPreparedStatement(STATEMENT_SELECT_ALL_USERNAMES) { statement ->
            statement.executeQuery()

            val resultSet = statement.executeQuery()
            while (resultSet.next()) {
                val uniqueId = resultSet.getObject("profile_uuid") as UUID
                val username = resultSet.getString("profile_username")!!
                identities.add(MinecraftIdentity(uniqueId, username))
            }
        }
        return identities
    }

    suspend fun save(userData: CloudUserData) {
        val serializedPersistentData = userData.properties.toJson()
        vault.runAction { connection ->
            val tagsArray = connection.createArrayOf("text", userData.tags.data.map(Key::asString).toTypedArray())

            val statement = connection.prepareStatement(STATEMENT_INSERT_USER)
            statement.setObject(1, userData.uniqueId)
            statement.setNull(2, Types.BIGINT)
            statement.setString(3, serializedPersistentData.toString())
            statement.setArray(4, tagsArray)
            statement.setNull(5, Types.BIGINT)
            statement.setString(6, serializedPersistentData.toString())
            statement.setArray(7, tagsArray)
            statement.executeUpdate()
        }
    }

    @Suppress("UNCHECKED_CAST")
    private suspend fun parseUserData(resultSet: ResultSet): MutableCloudUserData {
        val uniqueId = resultSet.getObject("player_uuid") as UUID
        val properties = MutablePropertyMapState(gson.fromJson<MutableMap<Key, JsonElement>>(resultSet.getString("properties"), typeOf<MutableMap<Key, JsonElement>>().javaType))
        val tags = MutableTagSetState((resultSet.getArray("tags").array as Array<String>).map(Key::key).toMutableSet())

        return MutableCloudUserData(
            minecraftProfileProvider.profile(uniqueId)!!,
            properties,
            tags,
        )
    }

    @Suppress("ktlint:standard:max-line-length")
    companion object {
        @Language("PostgreSQL")
        private const val STATEMENT_CREATE_USERS_TABLE = "CREATE TABLE IF NOT EXISTS voxcloud_users (player_uuid UUID NOT NULL REFERENCES voxcloud_minecraft_profiles(profile_uuid) PRIMARY KEY, discord_id BIGINT DEFAULT NULL, properties JSON NOT NULL, tags TEXT[] NOT NULL);"

        @Language("PostgreSQL")
        private const val STATEMENT_SELECT_USER_WITH_NAME = "SELECT u.player_uuid, u.discord_id, u.properties, u.tags FROM voxcloud_users u JOIN voxcloud_minecraft_profiles mp on mp.profile_uuid = u.player_uuid WHERE mp.profile_username = ?;"

        @Language("PostgreSQL")
        private const val STATEMENT_SELECT_USER_WITH_UUID = "SELECT player_uuid, discord_id, properties, tags FROM voxcloud_users WHERE player_uuid = ?;"

        @Language("PostgreSQL")
        private const val STATEMENT_SELECT_USER_WITH_SNOWFLAKE = "SELECT player_uuid, discord_id, properties, tags FROM voxcloud_users WHERE discord_id = ?;"

        @Language("PostgreSQL")
        private const val STATEMENT_INSERT_USER = "INSERT INTO voxcloud_users (player_uuid, discord_id, properties, tags) VALUES (?, ?, ?::JSON, ?) ON CONFLICT (player_uuid) DO UPDATE SET discord_id=?, properties=?::JSON, tags=?;"

        @Language("PostgreSQL")
        private const val STATEMENT_SELECT_ALL_USERNAMES = "SELECT mp.profile_uuid, mp.profile_username FROM voxcloud_users u JOIN voxcloud_minecraft_profiles mp ON mp.profile_uuid = u.player_uuid;"

        @Language("PostgreSQL")
        private const val STATEMENT_SELECT_MULTIPLE_USERS_WITH_UUID = "SELECT player_uuid, discord_id, properties, tags FROM voxcloud_users WHERE player_uuid IN (?);"
    }
}
