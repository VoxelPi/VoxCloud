package net.voxelpi.voxcloud.cloud.api.cache.json

import io.lettuce.core.json.JsonArray
import io.lettuce.core.json.JsonValue

public class GsonJsonArray(
    override val json: com.google.gson.JsonArray,
) : GsonJsonValue(json), JsonArray {

    override fun add(element: JsonValue?): JsonArray {
        json.add((element as GsonJsonValue?)?.json)
        return this
    }

    override fun addAll(element: JsonArray?) {
        json.addAll((element as GsonJsonArray?)?.json ?: com.google.gson.JsonArray())
    }

    override fun asList(): List<JsonValue?> {
        return json.map(GsonJsonValue::wrap)
    }

    override fun get(index: Int): JsonValue? {
        return json.get(index)?.let(GsonJsonValue::wrap)
    }

    override fun getFirst(): JsonValue? {
        return json.firstOrNull()?.let(GsonJsonValue::wrap)
    }

    override fun iterator(): Iterator<JsonValue?> {
        return asList().iterator()
    }

    override fun remove(index: Int): JsonValue? {
        return json.remove(index)?.let(GsonJsonValue::wrap)
    }

    override fun replace(index: Int, newElement: JsonValue?): JsonValue? {
        return json.set(index, (newElement as GsonJsonValue?)?.json)?.let(GsonJsonValue::wrap)
    }

    override fun swap(index: Int, newElement: JsonValue?): JsonArray {
        json.set(index, (newElement as GsonJsonValue?)?.json)
        return this
    }

    override fun size(): Int {
        return json.size()
    }

    override fun asJsonArray(): GsonJsonArray {
        return this
    }
}
