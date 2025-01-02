package net.voxelpi.voxcloud.cloud.vault

import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import net.voxelpi.voxcloud.cloud.api.vault.CloudVault
import org.spongepowered.configurate.objectmapping.ConfigSerializable
import javax.sql.DataSource

class HikariCloudVault() : CloudVault {

    override val dataSource: DataSource
        get() = TODO("Not yet implemented")

    private var hikariDataSource: HikariDataSource? = null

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
    )
}
