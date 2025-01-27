package net.voxelpi.voxcloud.cloud.api.storage.property.state

import com.google.gson.FieldNamingPolicy
import com.google.gson.GsonBuilder
import com.google.gson.JsonElement
import net.kyori.adventure.key.Key
import net.voxelpi.voxcloud.cloud.api.serialization.gson.registerVoxCloudNetworkTypeAdapters
import net.voxelpi.voxcloud.cloud.api.storage.property.Property

public data class MutablePropertyMapState(
    override val data: MutableMap<Key, JsonElement> = mutableMapOf(),
) : PropertyMapState {

    private val gson = GsonBuilder().apply {
        setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES)
        registerVoxCloudNetworkTypeAdapters()
    }.create()

    override fun contains(property: Property<*>): Boolean {
        return property.key in data
    }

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
}
