package net.voxelpi.voxcloud.cloud.api.cache.json

import com.google.gson.FieldNamingPolicy
import com.google.gson.GsonBuilder
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.google.gson.JsonSyntaxException
import io.lettuce.core.json.JsonValue
import io.lettuce.core.json.RedisJsonException
import java.nio.ByteBuffer

/**
 * A lettuce json parser that uses the gson library.
 * This cannot extend the DefaultJsonParser, because it uses some classes from the jackson library.
 */
public class GsonJsonParser : io.lettuce.core.json.JsonParser {

    internal val gson = GsonBuilder().apply {
        setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES)
    }.create()

    override fun loadJsonValue(bytes: ByteBuffer?): JsonValue? {
        return bytes?.let { UnprocessedJsonValue(it, this) }
    }

    override fun createJsonValue(bytes: ByteBuffer): JsonValue {
        val array = ByteArray(bytes.remaining())
        bytes.get(array)
        return createJsonValue(array.toString(Charsets.UTF_8))
    }

    override fun createJsonValue(value: String): JsonValue {
        try {
            val json = JsonParser.parseString(value)
            return GsonJsonValue.wrap(json)
        } catch (exception: JsonSyntaxException) {
            throw RedisJsonException("Could not parse json value", exception)
        }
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
