package net.voxelpi.voxcloud.cloud.api.storage.property

import com.google.gson.FieldNamingPolicy
import com.google.gson.GsonBuilder
import com.google.gson.JsonObject
import io.lettuce.core.ExperimentalLettuceCoroutinesApi
import io.lettuce.core.api.coroutines
import io.lettuce.core.json.JsonPath
import io.lettuce.core.json.arguments.JsonMsetArgs
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import net.kyori.adventure.key.Key
import net.voxelpi.voxcloud.cloud.api.cache.CloudCache
import net.voxelpi.voxcloud.cloud.api.cache.gsonGet
import net.voxelpi.voxcloud.cloud.api.cache.gsonSet
import net.voxelpi.voxcloud.cloud.api.cache.redisJsonValue
import net.voxelpi.voxcloud.cloud.api.serialization.gson.registerVoxCloudNetworkTypeAdapters
import net.voxelpi.voxcloud.cloud.api.storage.property.state.MutablePropertyMapPatch
import net.voxelpi.voxcloud.cloud.api.storage.property.state.MutablePropertyMapState
import net.voxelpi.voxcloud.cloud.api.storage.property.state.PropertyMapState

@OptIn(ExperimentalLettuceCoroutinesApi::class, DelicateCoroutinesApi::class)
public class MutableSyncedPropertyMap(
    private val cache: CloudCache,
    public val key: String,
    public val unwatchOnDelete: Boolean = true,
) : MutablePropertyMap {

    private val state: MutablePropertyMapState = MutablePropertyMapState()

    private val watcher = cache.watchKey(key) { action ->
        when (action) {
            "del", "getdel" -> {
                onDelete.invoke()
                if (unwatchOnDelete) {
                    cleanup()
                }
            }
            else -> {
                GlobalScope.launch(Dispatchers.IO) {
                    load()
                    onUpdate()
                }
            }
        }
    }

    private val gson = GsonBuilder().apply {
        setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES)
        registerVoxCloudNetworkTypeAdapters()
    }.create()

    public var onUpdate: () -> Unit = {}

    public var onDelete: () -> Unit = {}

    public fun cleanup() {
        watcher.unwatch()
    }

    public val active: Boolean
        get() = watcher.active

    public suspend fun load(): Result<Unit> {
        val fullJson = cache.connection.coroutines().gsonGet(key, JsonPath.ROOT_PATH).firstOrNull()?.asJsonArray?.firstOrNull()
            ?: return Result.failure(RuntimeException("Key '$key' not found in the cloud cache"))

        if (fullJson !is JsonObject) {
            return Result.failure(RuntimeException("Key '$key' is not a json object"))
        }

        state.clear()
        for ((keyString, value) in fullJson.entrySet()) {
            if (!Key.parseable(keyString)) {
                continue
            }
            state[Key.key(keyString)] = value
        }
        return Result.success(Unit)
    }

    public suspend fun clear() {
        cache.connection.coroutines().gsonSet(key, JsonPath.ROOT_PATH, JsonObject())
        state.clear()
    }

    override fun contains(key: Key): Boolean {
        return key in state
    }

    override fun contains(property: Property<*>): Boolean {
        return property in state
    }

    override fun <T> get(property: Property<T>): T? {
        return state[property]
    }

    override suspend fun <T> set(property: Property<T>, value: T) {
        val json = property.dataType.serializeValue(value, gson)
        cache.connection.coroutines().gsonSet(key, property.key.jsonPath(), json)
        state[property] = value
    }

    override suspend fun remove(property: Key) {
        cache.connection.coroutines().jsonDel(key, property.jsonPath())
        state.remove(property)
    }

    override fun state(): MutablePropertyMapState {
        return state.copy()
    }

    override suspend fun modify(action: suspend MutablePropertyMapPatch.() -> Unit) {
        val state = state.copy()
        val patch = MutablePropertyMapPatch(state)
        patch.action()
        if (patch.removedKeys.isNotEmpty()) {
            cache.connection.coroutines().gsonSet(key, JsonPath.ROOT_PATH, patch.toJson())
            state.data.keys.removeAll(patch.removedKeys)
            state.data.putAll(patch.data)
        } else {
            cache.connection.coroutines().jsonMSet(
                patch.data.map { (key, value) ->
                    JsonMsetArgs<String, String>(this.key, key.jsonPath(), value.redisJsonValue())
                }
            )
            state.data.putAll(patch.data)
        }
    }

    private fun Key.jsonPath(): JsonPath {
        return JsonPath.of("$.${asString()}")
    }

    public companion object {
        public suspend fun create(cache: CloudCache, key: String, initialData: PropertyMapState, unwatchOnDelete: Boolean = true): MutableSyncedPropertyMap {
            cache.connection.coroutines().gsonSet(key, JsonPath.ROOT_PATH, initialData.toJson())
            val propertyMap = MutableSyncedPropertyMap(cache, key, unwatchOnDelete)
            propertyMap.load()
            return propertyMap
        }

        public suspend fun create(cache: CloudCache, key: String, unwatchOnDelete: Boolean = true, builder: MutablePropertyMapState.() -> Unit): MutableSyncedPropertyMap {
            val initialData = MutablePropertyMapState()
            initialData.apply(builder)
            return create(cache, key, initialData, unwatchOnDelete)
        }

        public suspend fun load(cache: CloudCache, key: String, unwatchOnDelete: Boolean = true): MutableSyncedPropertyMap {
            val propertyMap = MutableSyncedPropertyMap(cache, key, unwatchOnDelete)
            propertyMap.load()
            return propertyMap
        }

        public suspend fun uninitialized(cache: CloudCache, key: String, unwatchOnDelete: Boolean = true): MutableSyncedPropertyMap {
            val propertyMap = MutableSyncedPropertyMap(cache, key, unwatchOnDelete)
            return propertyMap
        }
    }
}
