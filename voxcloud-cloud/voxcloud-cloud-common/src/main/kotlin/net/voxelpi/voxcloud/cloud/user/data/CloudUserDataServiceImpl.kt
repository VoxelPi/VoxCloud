package net.voxelpi.voxcloud.cloud.user.data

import com.google.gson.FieldNamingPolicy
import com.google.gson.GsonBuilder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import net.kyori.adventure.key.Key
import net.voxelpi.voxcloud.cloud.api.serialization.gson.registerVoxCloudNetworkTypeAdapters
import net.voxelpi.voxcloud.cloud.api.user.data.CloudUserData
import net.voxelpi.voxcloud.cloud.api.user.data.CloudUserDataService
import net.voxelpi.voxcloud.cloud.api.user.data.MutableCloudUserData
import net.voxelpi.voxcloud.cloud.api.user.profile.MinecraftProfileProvider
import net.voxelpi.voxcloud.cloud.api.vault.CloudVault
import org.intellij.lang.annotations.Language
import java.sql.ResultSet
import java.sql.Types
import java.util.UUID
import kotlin.reflect.jvm.javaType
import kotlin.reflect.typeOf

class CloudUserDataServiceImpl(
    private val vault: CloudVault,
    private val minecraftProfileProvider: MinecraftProfileProvider,
) : CloudUserDataService {

    private val gson = GsonBuilder().apply {
        registerVoxCloudNetworkTypeAdapters()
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

    override suspend fun exists(uniqueId: UUID): Boolean {
        return vault.runPreparedStatement(STATEMENT_SELECT_USER_WITH_UUID) { statement ->
            statement.setObject(1, uniqueId)

            val resultSet = statement.executeQuery()
            return@runPreparedStatement resultSet.next()
        }
    }

    override suspend fun load(uniqueId: UUID): CloudUserData? {
        return vault.runPreparedStatement(STATEMENT_SELECT_USER_WITH_UUID) { statement ->
            statement.setObject(1, uniqueId)

            val resultSet = statement.resultSet
            if (!resultSet.next()) {
                return@runPreparedStatement null
            }

            parseUserData(resultSet)
        }
    }

    override suspend fun load(uniqueIds: Collection<UUID>): List<CloudUserData> {
        val userDataList = mutableListOf<MutableCloudUserData>()
        vault.runPreparedStatement(STATEMENT_SELECT_MULTIPLE_USERS_WITH_UUID) { statement ->
            val array = statement.connection.createArrayOf("UUID", uniqueIds.toTypedArray())
            statement.setArray(1, array)

            val resultSet = statement.executeQuery()
            while (resultSet.next()) {
                userDataList.add(parseUserData(resultSet))
            }
        }
        return userDataList
    }

    override suspend fun load(username: String): CloudUserData? {
        return vault.runPreparedStatement(STATEMENT_SELECT_USER_WITH_NAME) { statement ->
            statement.setString(1, username)

            val resultSet = statement.resultSet
            if (!resultSet.next()) {
                return@runPreparedStatement null
            }

            parseUserData(resultSet)
        }
    }

    override suspend fun save(userData: CloudUserData) {
        val serializedPersistentData = gson.toJson(userData.persistentProperties)
        vault.runPreparedStatement(STATEMENT_INSERT_USER) { statement ->
            statement.setObject(1, userData.uniqueId)
            statement.setNull(2, Types.BIGINT)
            statement.setString(3, serializedPersistentData)
            statement.setNull(4, Types.BIGINT)
            statement.setString(5, serializedPersistentData)
            statement.execute()
        }
    }

    private suspend fun parseUserData(resultSet: ResultSet): MutableCloudUserData {
        val uniqueId = resultSet.getObject("player_uuid") as UUID
        val persistentData = gson.fromJson<MutableMap<Key, String>>(resultSet.getString("persistent_data"), typeOf<MutableMap<Key, String>>().javaType)

        return MutableCloudUserData(
            minecraftProfileProvider.profile(uniqueId)!!,
            persistentData,
        )
    }

    @Suppress("ktlint:standard:max-line-length")
    companion object {
        @Language("PostgreSQL")
        private const val STATEMENT_CREATE_USERS_TABLE = "CREATE TABLE IF NOT EXISTS voxcloud_users (player_uuid UUID NOT NULL REFERENCES voxcloud_minecraft_profiles(profile_uuid) PRIMARY KEY, discord_id BIGINT DEFAULT NULL, persistent_data JSON NOT NULL);"

        @Language("PostgreSQL")
        private const val STATEMENT_SELECT_USER_WITH_NAME = "SELECT u.player_uuid, u.discord_id, u.persistent_data FROM voxcloud_users u JOIN voxcloud_minecraft_profiles mp on mp.profile_uuid = u.player_uuid WHERE mp.profile_username = ?;"

        @Language("PostgreSQL")
        private const val STATEMENT_SELECT_USER_WITH_UUID = "SELECT discord_id, persistent_data FROM voxcloud_users WHERE player_uuid = ?;"

        @Language("PostgreSQL")
        private const val STATEMENT_SELECT_USER_WITH_SNOWFLAKE = "SELECT player_uuid, persistent_data FROM voxcloud_users WHERE discord_id = ?;"

        @Language("PostgreSQL")
        private const val STATEMENT_INSERT_USER = "INSERT INTO voxcloud_users (player_uuid, discord_id, persistent_data) VALUES (?, ?, ?) ON CONFLICT (player_uuid) DO UPDATE SET discord_id=?, persistent_data=?;"

        @Language("PostgreSQL")
        private const val STATEMENT_SELECT_ALL_USERNAMES = "SELECT mp.profile_username FROM voxcloud_users u JOIN voxcloud_minecraft_profiles mp ON mp.profile_uuid = u.player_uuid;"

        @Language("PostgreSQL")
        private const val STATEMENT_SELECT_MULTIPLE_USERS_WITH_UUID = "SELECT player_uuid, discord_id, persistent_data FROM voxcloud_users WHERE player_uuid IN (?);"
    }
}
