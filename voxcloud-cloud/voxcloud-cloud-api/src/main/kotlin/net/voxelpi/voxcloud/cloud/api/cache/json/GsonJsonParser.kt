package net.voxelpi.voxcloud.cloud.api.cache.json

import com.google.gson.FieldNamingPolicy
import com.google.gson.GsonBuilder
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import io.lettuce.core.json.DefaultJsonParser
import io.lettuce.core.json.JsonValue
import java.nio.ByteBuffer

public class GsonJsonParser : DefaultJsonParser() {

    internal val gson = GsonBuilder().apply {
        setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES)
    }.create()

    override fun createJsonValue(bytes: ByteBuffer): JsonValue {
        val array = ByteArray(bytes.remaining())
        bytes.get(array)
        return createJsonValue(array.toString())
    }

    override fun createJsonValue(value: String): JsonValue {
        val json = JsonParser.parseString(value)
        return GsonJsonValue.wrap(json)
    }

    override fun createJsonObject(): GsonJsonObject {
        return GsonJsonObject(JsonObject())
    }

    override fun createJsonArray(): GsonJsonArray {
        return GsonJsonArray(JsonArray())
    }

    override fun fromObject(`object`: Any?): JsonValue? {
        val json = gson.toJsonTree(`object`)
        return GsonJsonValue.wrap(json)
    }
}
