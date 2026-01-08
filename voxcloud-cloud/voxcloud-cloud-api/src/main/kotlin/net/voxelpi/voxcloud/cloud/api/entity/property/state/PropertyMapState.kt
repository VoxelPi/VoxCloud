package net.voxelpi.voxcloud.cloud.api.entity.property.state

import com.google.gson.JsonElement
import com.google.gson.JsonObject
import net.kyori.adventure.key.Key
import net.voxelpi.voxcloud.cloud.api.entity.property.PropertyMapView

public interface PropertyMapState : PropertyMapView {

    public val data: Map<Key, JsonElement>

    public operator fun get(key: Key): JsonElement?

    public fun toJson(): JsonObject {
        val json = JsonObject()
        for ((key, value) in data) {
            json.add(key.asString(), value)
        }
        return json
    }

    /**
     * Creates a mutable copy of this property map state.
     */
    public fun mutableCopy(): MutablePropertyMapState {
        return MutablePropertyMapState(data.toMutableMap())
    }

    /**
     * Creates a modified copy of this property map state.
     */
    public fun modify(action: (MutablePropertyMapState) -> Unit): PropertyMapState {
        return mutableCopy().apply(action)
    }
}
