package net.voxelpi.voxcloud.cloud.cache

import io.lettuce.core.ClientOptions
import io.lettuce.core.MaintNotificationsConfig
import io.lettuce.core.RedisClient
import io.lettuce.core.RedisURI
import io.lettuce.core.api.StatefulRedisConnection
import io.lettuce.core.pubsub.RedisPubSubAdapter
import io.lettuce.core.pubsub.StatefulRedisPubSubConnection
import net.voxelpi.voxcloud.cloud.api.cache.CloudCache
import net.voxelpi.voxcloud.cloud.api.cache.CloudCacheKeyWatcher
import net.voxelpi.voxcloud.cloud.api.cache.json.GsonJsonParser
import org.spongepowered.configurate.objectmapping.ConfigSerializable
import java.io.IOException
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

class RedisCloudCache(
    config: Config,
) : CloudCache {

    val client: RedisClient

    override val connection: StatefulRedisConnection<String, String>
        get() = _connection ?: throw IOException("Cloud cache is not connected")

    private var _connection: StatefulRedisConnection<String, String>? = null

    val pubSubConnection: StatefulRedisPubSubConnection<String, String>
        get() = _pubSubConnection ?: throw IOException("Cloud cache is not connected")

    private var _pubSubConnection: StatefulRedisPubSubConnection<String, String>? = null

    private val keyspaceListener = KeyspaceListener()

    init {
        val redisUri = RedisURI.Builder.redis(config.host, config.port).apply {
            if (config.password != null) {
                withAuthentication(config.username, config.password)
            }
        }.build()

        client = RedisClient.create(redisUri)

        val options = ClientOptions.builder().apply {
            jsonParser { GsonJsonParser() }
            maintNotificationsConfig(MaintNotificationsConfig.disabled())
        }
        client.options = options.build()
    }

    /**
     * Connect to redis.
     */
    fun connect(): Result<Unit> = runCatching {
        _connection = client.connect()
        _pubSubConnection = client.connectPubSub()
        _pubSubConnection?.addListener(keyspaceListener)
        _pubSubConnection?.sync()?.psubscribe(KEYSPACE_NOTIFICATION_CHANNEL_PATTERN)
    }

    /**
     * Disconnect from redis.
     */
    fun disconnect() {
        _connection?.close()
    }

    /**
     * Shutdown the redis client.
     */
    fun shutdown() {
        disconnect()
        client.shutdown()
    }

    override fun watchKey(key: String, onUpdate: (String) -> Unit): CloudCacheKeyWatcher.Single {
        val watcher = RedisCloudCacheKeyWatcher.Single(this, key)
        keyspaceListener.keyWatchers[watcher.uniqueId] = (key to onUpdate)
        return watcher
    }

    override fun unwatchKey(key: String) {
        keyspaceListener.keyWatchers.values.removeAll { it.first == key }
    }

    fun unwatchKey(watcherId: UUID) {
        keyspaceListener.keyWatchers.remove(watcherId)
    }

    override fun watchKeyPrefix(keyPrefix: String, onUpdate: (String, String) -> Unit): RedisCloudCacheKeyWatcher.Prefixed {
        val watcher = RedisCloudCacheKeyWatcher.Prefixed(this, keyPrefix)
        keyspaceListener.keyPrefixWatchers[watcher.uniqueId] = (keyPrefix to onUpdate)
        return watcher
    }

    override fun unwatchKeyPrefix(keyPrefix: String) {
        keyspaceListener.keyPrefixWatchers.values.removeAll { it.first == keyPrefix }
    }

    fun unwatchKeyPrefix(watcherId: UUID) {
        keyspaceListener.keyPrefixWatchers.remove(watcherId)
    }

    @ConfigSerializable
    @JvmRecord
    data class Config(
        val host: String,
        val port: Int,
        val username: String?,
        val password: String?,
    )

    private class KeyspaceListener : RedisPubSubAdapter<String, String>() {

        val keyPrefixWatchers: MutableMap<UUID, Pair<String, (String, String) -> Unit>> = ConcurrentHashMap()
        val keyWatchers: MutableMap<UUID, Pair<String, (String) -> Unit>> = ConcurrentHashMap()

        override fun message(pattern: String, channel: String, message: String) {
            // Only listen to keyspace notification channel.
            if (pattern != KEYSPACE_NOTIFICATION_CHANNEL_PATTERN) {
                return
            }

            // Get the modified key.
            val key = channel.substring(KEYSPACE_NOTIFICATION_CHANNEL_PATTERN.length - 1)

            // Call all relevant watchers.
            for ((watchedKey, action) in keyWatchers.values.toList()) {
                if (key == watchedKey) {
                    action.invoke(message)
                }
            }
            for ((watchedKeyPrefix, action) in keyPrefixWatchers.values.toList()) {
                if (key.startsWith(watchedKeyPrefix)) {
                    action.invoke(key, message)
                }
            }
        }
    }

    companion object {
        private const val KEYSPACE_NOTIFICATION_CHANNEL_PATTERN = "__keyspace@0__:*"
    }
}
