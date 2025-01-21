package net.voxelpi.voxcloud.cloud.cache

import io.lettuce.core.ClientOptions
import io.lettuce.core.RedisClient
import io.lettuce.core.RedisURI
import io.lettuce.core.api.StatefulRedisConnection
import net.voxelpi.voxcloud.cloud.api.cache.CloudCache
import net.voxelpi.voxcloud.cloud.api.cache.json.GsonJsonParser
import org.spongepowered.configurate.objectmapping.ConfigSerializable
import reactor.core.publisher.Mono
import java.io.IOException

class RedisCloudCache(
    config: Config,
) : CloudCache {

    val client: RedisClient

    override val connection: StatefulRedisConnection<String, String>
        get() = _connection ?: throw IOException("Cloud cache is not connected")

    private var _connection: StatefulRedisConnection<String, String>? = null

    init {
        val redisUri = RedisURI.Builder.redis(config.host, config.port).apply {
            if (config.password != null) {
                withAuthentication(config.username, config.password)
            }
        }.build()

        client = RedisClient.create(redisUri)

        val options = ClientOptions.builder().apply {
            jsonParser(Mono.create { GsonJsonParser() })
        }
        client.options = options.build()
    }

    /**
     * Connect to redis.
     */
    fun connect(): Result<Unit> {
        return runCatching {
            _connection = client.connect()
        }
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

    @ConfigSerializable
    @JvmRecord
    data class Config(
        val host: String,
        val port: Int,
        val username: String?,
        val password: String?,
    )
}
