package net.voxelpi.voxcloud.cloud.api.vault

import java.sql.Connection
import java.sql.PreparedStatement
import javax.sql.DataSource

/**
 * The vault database of the cloud.
 * This is where the persistent data of the cloud is stored.
 */
public abstract class CloudVault {

    /**
     * The [DataSource] of the vault.
     */
    public abstract val dataSource: DataSource

    /**
     * Runs the given [action] on the vault database.
     * The action is performed by the [kotlinx.coroutines.Dispatchers.IO] dispatcher.
     */
    public suspend inline fun <R> runAction(action: (connection: Connection) -> R): R {
        return dataSource.connection.use { connection ->
            action.invoke(connection)
        }
    }

    /**
     * Runs the given [action] on the given [statement].
     * The action is performed by the [kotlinx.coroutines.Dispatchers.IO] dispatcher.
     */
    @Suppress("SqlSourceToSinkFlow")
    public suspend inline fun <R> runPreparedStatement(statement: String, action: (statement: PreparedStatement) -> R): R {
        return dataSource.connection.use { connection ->
            connection.prepareStatement(statement).use {
                action.invoke(it)
            }
        }
    }
}
