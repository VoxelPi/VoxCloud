package net.voxelpi.voxcloud.cloud.api.storage.property.state

import com.google.gson.JsonElement
import com.google.gson.JsonObject
import net.kyori.adventure.key.Key
import net.voxelpi.voxcloud.cloud.api.storage.property.PropertyMap
import kotlin.collections.iterator

public interface PropertyMapState : PropertyMap {

    public val data: Map<Key, JsonElement>

    public operator fun get(key: Key): JsonElement?

    public fun toJson(): JsonObject {
        val json = JsonObject()
        for ((key, value) in data) {
            json.add(key.asString(), value)
        }
        return json
    }
}
