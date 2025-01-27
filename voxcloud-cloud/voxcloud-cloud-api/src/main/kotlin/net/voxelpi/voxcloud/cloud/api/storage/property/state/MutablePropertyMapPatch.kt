package net.voxelpi.voxcloud.cloud.api.storage.property.state

import com.google.gson.FieldNamingPolicy
import com.google.gson.GsonBuilder
import com.google.gson.JsonElement
import net.kyori.adventure.key.Key
import net.voxelpi.voxcloud.cloud.api.serialization.gson.registerVoxCloudNetworkTypeAdapters
import net.voxelpi.voxcloud.cloud.api.storage.property.Property

public data class MutablePropertyMapPatch(
    override val base: PropertyMapState,
    override val data: MutableMap<Key, JsonElement> = mutableMapOf(),
    override val removedKeys: MutableSet<Key> = mutableSetOf(),
) : PropertyMapPatch {

    private val gson = GsonBuilder().apply {
        setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES)
        registerVoxCloudNetworkTypeAdapters()
    }.create()

    override fun contains(property: Property<*>): Boolean {
        if (property.key in removedKeys) {
            return false
        }
        return property.key in data || property in base
    }

    override fun contains(key: Key): Boolean {
        if (key in removedKeys) {
            return false
        }
        return key in data || key in base
    }

    override fun <T> get(property: Property<T>): T? {
        if (property.key in removedKeys) {
            return null
        }

        if (property.key in data) {
            val json = data[property.key] ?: return null
            return property.dataType.deserializeValue(json, gson)
        }
        return base[property]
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

    public fun <T> set(property: Property<T>, value: T) {
        if (property.key in removedKeys) {
            removedKeys.remove(property.key)
        }
        val json = property.dataType.serializeValue(value, gson)
        data[property.key] = json
    }

    public fun remove(property: Property<*>) {
        removedKeys.add(property.key)
        data.remove(property.key)
    }

    override fun state(): MutablePropertyMapState {
        val data = base.data.toMutableMap()
        data.keys.removeAll(removedKeys)
        data.putAll(this.data)
        return MutablePropertyMapState(data)
    }
}
