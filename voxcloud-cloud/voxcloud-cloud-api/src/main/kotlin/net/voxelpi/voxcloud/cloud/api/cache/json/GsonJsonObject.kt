package net.voxelpi.voxcloud.cloud.api.cache.json

import io.lettuce.core.json.JsonObject
import io.lettuce.core.json.JsonValue

public class GsonJsonObject(
    override val json: com.google.gson.JsonObject,
) : JsonObject, GsonJsonValue(json) {

    override fun put(key: String, element: JsonValue): JsonObject? {
        json.add(key, (element as GsonJsonObject).json)
        return this
    }

    override fun get(key: String): JsonValue? {
        return json.get(key)?.let(GsonJsonValue::wrap)
    }

    override fun remove(key: String): JsonValue? {
        return json.remove(key)?.let(GsonJsonValue::wrap)
    }

    override fun size(): Int {
        return json.size()
    }

    override fun asJsonObject(): GsonJsonObject {
        return this
    }
}
