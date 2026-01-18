package net.voxelpi.voxcloud.cloud.api.entity.property.state

import com.google.gson.FieldNamingPolicy
import com.google.gson.GsonBuilder
import com.google.gson.JsonElement
import net.kyori.adventure.key.Key
import net.voxelpi.voxcloud.cloud.api.entity.property.data.Property
import net.voxelpi.voxcloud.cloud.api.serialization.gson.registerVoxCloudTypeAdapters

public data class MutablePropertyMapPatch(
    override val base: PropertyMapState,
    override val data: MutableMap<Key, JsonElement> = mutableMapOf(),
    override val removedKeys: MutableSet<Key> = mutableSetOf(),
) : PropertyMapPatch {

    private val gson = GsonBuilder().apply {
        setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES)
        registerVoxCloudTypeAdapters()
    }.create()

    override val size: Int
        get() = (base.data.keys + data.keys - removedKeys).size

    override fun contains(key: Key): Boolean {
        if (key in removedKeys) {
            return false
        }
        return key in data || key in base
    }

    override fun <T> get(property: Property<T>): T? {
        return get(property.key)?.let { property.dataType.deserializeValue(it, gson) }
    }

    override fun get(key: Key): JsonElement? {
        if (key in removedKeys) {
            return null
        }

        if (key in data) {
            return data[key]
        }
        return base[key]
    }

    public operator fun <T> set(property: Property<T>, value: T) {
        val json = property.dataType.serializeValue(value, gson)
        set(property.key, json)
    }

    public operator fun set(key: Key, value: JsonElement) {
        if (key in removedKeys) {
            removedKeys.remove(key)
        }
        data[key] = value
    }

    public fun <T> remove(property: Property<T>): T? {
        val json = remove(property.key)
        return json?.let { property.dataType.deserializeValue(it, gson) }
    }

    public fun remove(key: Key): JsonElement? {
        if (key in removedKeys) {
            return null
        }

        removedKeys.add(key)
        val lastPatchJson = data.remove(key)
        val lastBaseJson = base[key]

        if (lastPatchJson != null) {
            return lastPatchJson
        }
        if (lastBaseJson != null) {
            return lastBaseJson
        }
        return null
    }

    override fun state(): MutablePropertyMapState {
        val data = base.data.toMutableMap()
        data.keys.removeAll(removedKeys)
        data.putAll(this.data)
        return MutablePropertyMapState(data)
    }
}
