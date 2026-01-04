package net.voxelpi.voxcloud.cloud.api.entity.property.state

import com.google.gson.JsonElement
import com.google.gson.JsonObject
import net.kyori.adventure.key.Key
import net.voxelpi.voxcloud.cloud.api.entity.property.PropertyMapView

public interface PropertyMapPatch : PropertyMapView {

    public val base: PropertyMapState

    public val data: Map<Key, JsonElement>

    public val removedKeys: MutableSet<Key>

    public operator fun get(key: Key): JsonElement?

    public fun toJson(): JsonObject {
        val json = JsonObject()
        for ((key, value) in base.data) {
            json.add(key.asString(), value)
        }
        for ((key, value) in data) {
            json.add(key.asString(), value)
        }
        return json
    }

    public fun toJsonPatch(): JsonObject {
        val json = JsonObject()
        for ((key, value) in data) {
            json.add(key.asString(), value)
        }
        return json
    }
}
