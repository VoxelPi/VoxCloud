package net.voxelpi.voxcloud.cloud.api.cache.json

import com.google.gson.FieldNamingPolicy
import com.google.gson.GsonBuilder
import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import io.lettuce.core.json.JsonValue
import io.lettuce.core.json.RedisJsonException
import java.nio.ByteBuffer

public open class GsonJsonValue(
    public open val json: JsonElement,
) : JsonValue {

    override fun toString(): String {
        return json.toString()
    }

    override fun asByteBuffer(): ByteBuffer {
        return ByteBuffer.wrap(json.toString().toByteArray())
    }

    override fun isJsonArray(): Boolean {
        return json.isJsonArray
    }

    override fun asJsonArray(): GsonJsonArray {
        return GsonJsonArray(json.asJsonArray)
    }

    override fun isJsonObject(): Boolean {
        return json.isJsonObject
    }

    override fun asJsonObject(): GsonJsonObject {
        return GsonJsonObject(json.asJsonObject)
    }

    override fun isString(): Boolean {
        return json.isJsonPrimitive && json.asJsonPrimitive.isString
    }

    override fun asString(): String {
        return json.asJsonPrimitive.asString
    }

    override fun isNumber(): Boolean {
        return json.isJsonPrimitive && json.asJsonPrimitive.isNumber
    }

    override fun asNumber(): Number {
        return json.asJsonPrimitive.asNumber
    }

    override fun isBoolean(): Boolean {
        return json.isJsonPrimitive && json.asJsonPrimitive.isBoolean
    }

    override fun asBoolean(): Boolean {
        return json.asJsonPrimitive.asBoolean
    }

    override fun isNull(): Boolean {
        return json.isJsonNull
    }

    override fun <T> toObject(type: Class<T>): T {
        val gson = GsonBuilder().apply {
            setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES)
        }.create()
        try {
            return gson.fromJson(json, type)
        } catch (exception: Exception) {
            throw RedisJsonException("Unable to map the provided JsonValue to ${type.name}", exception)
        }
    }

    public companion object {
        public fun wrap(jsonElement: JsonElement): GsonJsonValue {
            return when (jsonElement) {
                is JsonObject -> GsonJsonObject(jsonElement)
                is JsonArray -> GsonJsonArray(jsonElement)
                else -> GsonJsonValue(jsonElement)
            }
        }
    }
}
