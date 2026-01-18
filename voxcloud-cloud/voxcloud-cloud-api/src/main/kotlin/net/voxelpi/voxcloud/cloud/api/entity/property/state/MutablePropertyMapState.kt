package net.voxelpi.voxcloud.cloud.api.entity.property.state

import com.google.gson.FieldNamingPolicy
import com.google.gson.GsonBuilder
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import net.kyori.adventure.key.Key
import net.voxelpi.voxcloud.cloud.api.entity.property.data.Property
import net.voxelpi.voxcloud.cloud.api.serialization.gson.registerVoxCloudTypeAdapters
import kotlin.collections.removeAll

public data class MutablePropertyMapState(
    override val data: MutableMap<Key, JsonElement> = mutableMapOf(),
) : PropertyMapState {

    private val gson = GsonBuilder().apply {
        setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES)
        registerVoxCloudTypeAdapters()
    }.create()

    override val size: Int
        get() = data.size

    override fun contains(key: Key): Boolean {
        return key in data
    }

    override fun <T> get(property: Property<T>): T? {
        val json = data[property.key] ?: return null
        return property.dataType.deserializeValue(json, gson)
    }

    override fun get(key: Key): JsonElement? {
        return data[key]
    }

    public operator fun <T> set(property: Property<T>, value: T) {
        val json = property.dataType.serializeValue(value, gson)
        data[property.key] = json
    }

    public operator fun set(key: Key, value: JsonElement) {
        data[key] = value
    }

    public fun remove(property: Property<*>) {
        data.remove(property.key)
    }

    public fun remove(key: Key) {
        data.remove(key)
    }

    public fun clear() {
        data.clear()
    }

    override fun state(): MutablePropertyMapState {
        return MutablePropertyMapState(data.toMutableMap())
    }

    public fun applyPatch(patch: PropertyMapPatch) {
        data.keys.removeAll(patch.removedKeys)
        data.putAll(patch.data)
    }

    public fun applyPatch(builder: MutablePropertyMapPatch.() -> Unit) {
        val patch = MutablePropertyMapPatch(this)
        patch.apply(builder)
        applyPatch(patch)
    }

    public fun removeEphemeralProperties() {
        data.keys.removeAll { it.value().startsWith("temp/") }
    }

    override fun toString(): String {
        val root = JsonObject()
        for ((key, value) in data) {
            root.add(key.asString(), value)
        }
        return root.toString()
    }

    public companion object {
        public fun fromJson(json: JsonObject): MutablePropertyMapState {
            val data = mutableMapOf<Key, JsonElement>()
            for ((key, value) in json.entrySet()) {
                data[Key.key(value.asString)] = value
            }
            return MutablePropertyMapState(data)
        }
    }
}
