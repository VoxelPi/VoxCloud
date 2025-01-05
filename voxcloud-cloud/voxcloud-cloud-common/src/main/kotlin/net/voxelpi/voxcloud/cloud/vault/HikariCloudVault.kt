package net.voxelpi.voxcloud.cloud.vault

import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import net.voxelpi.voxcloud.cloud.api.vault.CloudVault
import org.spongepowered.configurate.objectmapping.ConfigSerializable
import java.io.IOException
import java.sql.Connection
import java.sql.PreparedStatement
import javax.sql.DataSource

class HikariCloudVault() : CloudVault {

    override val dataSource: DataSource
        get() = hikariDataSource ?: throw IOException("Cloud vault is not connected")

    private var hikariDataSource: HikariDataSource? = null

    /**
     * Connect to the cloud vault.
     */
    fun connect(config: Config): Result<Unit> {
        return runCatching {
            // Load driver
            Class.forName("org.postgresql.Driver")

            // Configure connection pool.
            val hikariConfig = HikariConfig()
            hikariConfig.jdbcUrl = "jdbc:postgresql://${config.host}:${config.port}/${config.database}"
            hikariConfig.username = config.username
            hikariConfig.password = config.password

            // Enable tcpKeepAlive.
            hikariConfig.addDataSourceProperty("tcpKeepAlive", "true")

            // Set pool name.
            hikariConfig.poolName = "voxcloud-vault"

            // Create connection pool.
            hikariDataSource = HikariDataSource(hikariConfig)

            // Test getConnection.
            hikariDataSource!!.connection.use {}
        }
    }

    /**
     * Disconnect from the cloud vault.
     */
    fun disconnect() {
        hikariDataSource?.close()
        hikariDataSource = null
    }

    override suspend fun <R> runAction(action: suspend (Connection) -> R): R {
        return withContext(Dispatchers.IO) {
            dataSource.connection.use { connection ->
                action.invoke(connection)
            }
        }
    }

    @Suppress("SqlSourceToSinkFlow")
    override suspend fun <R> runPreparedStatement(statement: String, action: suspend (PreparedStatement) -> R): R {
        return withContext(Dispatchers.IO) {
            dataSource.connection.use { connection ->
                connection.prepareStatement(statement).use {
                    action.invoke(it)
                }
            }
        }
    }

    @ConfigSerializable
    @JvmRecord
    data class Config(
        val host: String,
        val port: Int,
        val database: String,
        val username: String,
        val password: String,
    )
}
