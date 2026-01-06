package net.voxelpi.voxcloud.cloud.vault

import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.vault.CloudVault
import org.spongepowered.configurate.objectmapping.ConfigSerializable
import java.io.IOException
import javax.sql.DataSource

class HikariCloudVault(
    private val instanceId: CloudId,
) : CloudVault() {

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
            val hikariConfig = HikariConfig().apply {
                jdbcUrl = "jdbc:postgresql://${config.host}:${config.port}/${config.database}"
                username = config.username
                password = config.password

                maximumPoolSize = config.maximumPoolSize

                // Driver specific properties
                addDataSourceProperty("tcpKeepAlive", "true") // Enable tcpKeepAlive.
                addDataSourceProperty("ApplicationName", "VoxCloud ${instanceId.qualifier}")

                // Set pool name.
                poolName = "voxcloud-vault"
            }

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

    @ConfigSerializable
    @JvmRecord
    data class Config(
        val host: String,
        val port: Int,
        val database: String,
        val username: String,
        val password: String,
        val maximumPoolSize: Int,
    )
}
