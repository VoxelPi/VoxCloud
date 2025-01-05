package net.voxelpi.voxcloud.cloud.api.vault

import java.sql.Connection
import java.sql.PreparedStatement
import javax.sql.DataSource

/**
 * The vault database of the cloud.
 * This is where the persistent data of the cloud is stored.
 */
public interface CloudVault {

    /**
     * The [DataSource] of the vault.
     */
    public val dataSource: DataSource

    /**
     * Runs the given [action] on the vault database.
     * The action is performed by the [kotlinx.coroutines.Dispatchers.IO] dispatcher.
     */
    public suspend fun <R> runAction(action: suspend (connection: Connection) -> R): R

    /**
     * Runs the given [action] on the given [statement].
     * The action is performed by the [kotlinx.coroutines.Dispatchers.IO] dispatcher.
     */
    public suspend fun <R> runPreparedStatement(statement: String, action: suspend (statement: PreparedStatement) -> R): R
}
