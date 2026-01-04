package net.voxelpi.voxcloud.cloud.entity.property

import com.google.gson.FieldNamingPolicy
import com.google.gson.GsonBuilder
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import io.lettuce.core.ScriptOutputType
import io.lettuce.core.SetArgs
import io.lettuce.core.api.coroutines
import io.lettuce.core.api.coroutines.RedisCoroutinesCommands
import io.lettuce.core.json.JsonPath
import kotlinx.coroutines.delay
import net.kyori.adventure.key.Key
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.cache.CloudCache
import net.voxelpi.voxcloud.cloud.api.cache.gsonGet
import net.voxelpi.voxcloud.cloud.api.cache.gsonSet
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityCategory
import net.voxelpi.voxcloud.cloud.api.entity.property.data.Property
import net.voxelpi.voxcloud.cloud.api.entity.property.state.MutablePropertyMapPatch
import net.voxelpi.voxcloud.cloud.api.entity.property.state.MutablePropertyMapState
import net.voxelpi.voxcloud.cloud.api.entity.property.state.PropertyMapPatch
import net.voxelpi.voxcloud.cloud.api.entity.property.state.PropertyMapSnapshot
import net.voxelpi.voxcloud.cloud.api.entity.property.state.PropertyMapState
import net.voxelpi.voxcloud.cloud.api.link.CloudLink
import net.voxelpi.voxcloud.cloud.api.serialization.gson.registerVoxCloudTypeAdapters
import net.voxelpi.voxcloud.cloud.entity.CloudEntityServiceImpl
import net.voxelpi.voxcloud.cloud.link.protocol.cloudbound.entity.property.CloudBoundEntityPropertyMapApplyPatchPacket
import org.intellij.lang.annotations.Language
import java.util.UUID

abstract class AbstractEntityPropertyMap(
    protected val cache: CloudCache,
    protected val link: CloudLink,
    protected val entityService: CloudEntityServiceImpl,
    val category: CloudEntityCategory,
    val id: CloudId,
) {
    protected val mapKey = propertyMapKey(category, id)

    private val gson = GsonBuilder().apply {
        setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES)
        registerVoxCloudTypeAdapters()
    }.create()

    protected suspend fun cacheQueryVersion(): Long {
        return cache.connection.coroutines().get("$mapKey:version")?.toLong() ?: 0
    }

    protected suspend fun cacheQueryContains(key: Key): Boolean {
        return cache.connection.coroutines().jsonGet("$mapKey:entries", key.jsonPath()).firstOrNull() != null
    }

    protected suspend fun <T> cacheQueryProperty(property: Property<T>): T? {
        val json = cache.connection.coroutines().gsonGet("$mapKey:entries", property.key.jsonPath()).firstOrNull() ?: return null
        return property.dataType.deserializeValue(json, gson)
    }

    protected suspend fun cacheQueryState(): PropertyMapState {
        val fullJson = cache.connection.coroutines().gsonGet("$mapKey:entries", JsonPath.ROOT_PATH).firstOrNull()?.asJsonArray?.firstOrNull()
            ?: return MutablePropertyMapState()

        if (fullJson !is JsonObject) {
            return MutablePropertyMapState()
        }

        val data = mutableMapOf<Key, JsonElement>()
        for ((keyString, value) in fullJson.entrySet()) {
            if (!Key.parseable(keyString)) {
                continue
            }
            data[Key.key(keyString)] = value
        }
        return MutablePropertyMapState(data)
    }

    protected suspend fun cacheModifyProperties(action: MutablePropertyMapPatch.() -> Unit): Pair<PropertyMapSnapshot, PropertyMapPatch> {
        val cmd = cache.connection.coroutines()
        return withRedisLock(cmd) {
            // Get current state.
            val state = cacheQueryState().mutableCopy()

            // Apply the patch.
            val patch = MutablePropertyMapPatch(state)
            patch.apply(action)
            state.applyPatch(patch)

            // Save to the cache.
            cmd.gsonSet("$mapKey:entries", JsonPath.ROOT_PATH, state.toJson())
            val version = cmd.incr("$mapKey:version") ?: 0L
            Pair(PropertyMapSnapshot(state, version), patch)
        }
    }

    /**
     * Inform all other network nodes (excluding this node) about updated properties.
     */
    protected fun linkModifyProperties(patch: PropertyMapPatch, newVersion: Long) {
        link.sendPacketToCloud(
            CloudBoundEntityPropertyMapApplyPatchPacket(
                category.id,
                id,
                patch.data,
                patch.removedKeys,
                newVersion,
            )
        )
    }

    protected fun Key.jsonPath(): JsonPath {
        return JsonPath.of("$.${asString()}")
    }

    protected suspend inline fun <T> withRedisLock(
        cmd: RedisCoroutinesCommands<String, String>,
        ttlMillis: Long = 30_000,
        retryMillis: Long = 10,
        body: suspend () -> T,
    ): T {
        val lockKey = "$mapKey:lock"
        val owner = UUID.randomUUID().toString()

        // Acquire lock
        while (true) {
            if (cmd.set(lockKey, owner, SetArgs.Builder.nx().px(ttlMillis)) == "OK") {
                break
            }
            delay(retryMillis)
        }

        try {
            // Execute the function
            return body()
        } finally {
            // Remove the lock.
            cmd.eval<Long>(LUA_UNLOCK, ScriptOutputType.INTEGER, arrayOf(lockKey), owner)
        }
    }

    companion object {

        @Language("lua")
        const val LUA_UNLOCK = """
        if redis.call("GET", KEYS[1]) == ARGV[1] then
          return redis.call("DEL", KEYS[1])
        else
          return 0
        end
        """

        fun propertyMapKey(category: CloudEntityCategory, id: CloudId): String {
            return when (category) {
                is CloudEntityCategory.Identified -> "${category.id}:${id.uniqueId}:properties"
                is CloudEntityCategory.Singleton -> "${category.id}:properties"
            }
        }
    }
}
