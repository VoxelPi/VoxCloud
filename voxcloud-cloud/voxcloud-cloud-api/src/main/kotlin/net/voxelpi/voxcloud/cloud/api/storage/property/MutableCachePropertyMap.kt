package net.voxelpi.voxcloud.cloud.api.storage.property

import com.google.gson.FieldNamingPolicy
import com.google.gson.GsonBuilder
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import io.lettuce.core.ExperimentalLettuceCoroutinesApi
import io.lettuce.core.api.coroutines
import io.lettuce.core.json.JsonPath
import io.lettuce.core.json.arguments.JsonMsetArgs
import net.kyori.adventure.key.Key
import net.voxelpi.voxcloud.cloud.api.cache.CloudCache
import net.voxelpi.voxcloud.cloud.api.cache.gsonGet
import net.voxelpi.voxcloud.cloud.api.cache.gsonSet
import net.voxelpi.voxcloud.cloud.api.cache.redisJsonValue
import net.voxelpi.voxcloud.cloud.api.serialization.gson.registerVoxCloudNetworkTypeAdapters
import net.voxelpi.voxcloud.cloud.api.storage.property.state.MutablePropertyMapPatch
import net.voxelpi.voxcloud.cloud.api.storage.property.state.MutablePropertyMapState
import kotlin.collections.component1
import kotlin.collections.component2

@OptIn(ExperimentalLettuceCoroutinesApi::class)
public class MutableCachePropertyMap(
    private val cache: CloudCache,
    public val key: String,
) : MutableRemotePropertyMap {

    private val gson = GsonBuilder().apply {
        setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES)
        registerVoxCloudNetworkTypeAdapters()
    }.create()

    override suspend fun contains(property: Property<*>): Boolean {
        return cache.connection.coroutines().jsonGet(key, property.key.jsonPath()).firstOrNull() != null
    }

    override suspend fun contains(key: Key): Boolean {
        return cache.connection.coroutines().jsonGet(this.key, key.jsonPath()).firstOrNull() != null
    }

    override suspend fun <T> get(property: Property<T>): T? {
        val json = cache.connection.coroutines().gsonGet(key, property.key.jsonPath()).firstOrNull() ?: return null
        return property.dataType.deserializeValue(json, gson)
    }

    override suspend fun <T> set(property: Property<T>, value: T) {
        val json = property.dataType.serializeValue(value, gson)
        cache.connection.coroutines().gsonSet(key, property.key.jsonPath(), json)
    }

    override suspend fun remove(property: Key) {
        cache.connection.coroutines().jsonDel(key, property.jsonPath())
    }

    override suspend fun state(): MutablePropertyMapState {
        val fullJson = cache.connection.coroutines().gsonGet(key, JsonPath.ROOT_PATH).firstOrNull()?.asJsonArray?.firstOrNull()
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

    override suspend fun modify(action: suspend MutablePropertyMapPatch.() -> Unit) {
        val state = state()
        val patch = MutablePropertyMapPatch(state)
        patch.action()
        if (patch.removedKeys.isNotEmpty()) {
            cache.connection.coroutines().gsonSet(key, JsonPath.ROOT_PATH, patch.toJson())
        } else {
            cache.connection.coroutines().jsonMSet(
                patch.data.map { (key, value) ->
                    JsonMsetArgs<String, String>(this.key, key.jsonPath(), value.redisJsonValue())
                }
            )
        }
    }

    private fun Key.jsonPath(): JsonPath {
        return JsonPath.of("$.${asString()}")
    }
}
