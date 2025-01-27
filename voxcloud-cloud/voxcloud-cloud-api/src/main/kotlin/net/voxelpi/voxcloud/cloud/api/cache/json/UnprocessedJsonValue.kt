package net.voxelpi.voxcloud.cloud.api.cache.json

import io.lettuce.core.codec.StringCodec
import io.lettuce.core.json.JsonArray
import io.lettuce.core.json.JsonObject
import io.lettuce.core.json.JsonParser
import io.lettuce.core.json.JsonValue
import java.nio.ByteBuffer

/**
 * A wrapper around any of the implementations of the [JsonValue] provided by the implementation of the [JsonParser]
 * that is currently being used. The purpose of this class is to provide a lazy initialization mechanism and avoid any
 * deserialization in the event loop that processes the data coming from the Redis server.
 *
 *
 * This class is thread-safe and can be used in a multi-threaded environment.
 *
 * @author Tihomir Mateev
 *
 * @property unprocessedData the raw JSON data
 * @property parser the [JsonParser] that works with the current instance
 */
internal class UnprocessedJsonValue(
    private val unprocessedData: ByteBuffer,
    private val parser: JsonParser,
) : JsonValue {

    @Volatile
    private var jsonValue: JsonValue? = null

    override fun toString(): String {
        if (this.isDeserialized) {
            return jsonValue.toString()
        }

        synchronized(this) {
            if (this.isDeserialized) {
                return jsonValue.toString()
            }
            // if no deserialization took place, so no modification took place
            // in this case we can decode the source data as is
            return StringCodec.UTF8.decodeValue(unprocessedData)
        }
    }

    override fun asByteBuffer(): ByteBuffer? {
        if (this.isDeserialized) {
            return jsonValue!!.asByteBuffer()
        }

        synchronized(this) {
            if (this.isDeserialized) {
                return jsonValue!!.asByteBuffer()
            }
            // if no deserialization took place, so no modification took place
            // in this case we can decode the source data as is
            return unprocessedData
        }
    }

    public fun get(): JsonValue {
        lazilyDeserialize()
        return jsonValue!!
    }

    override fun isJsonArray(): Boolean {
        lazilyDeserialize()
        return jsonValue!!.isJsonArray()
    }

    override fun asJsonArray(): JsonArray? {
        lazilyDeserialize()
        return jsonValue!!.asJsonArray()
    }

    override fun isJsonObject(): Boolean {
        lazilyDeserialize()
        return jsonValue!!.isJsonObject()
    }

    override fun asJsonObject(): JsonObject? {
        lazilyDeserialize()
        return jsonValue!!.asJsonObject()
    }

    override fun isString(): Boolean {
        lazilyDeserialize()
        return jsonValue!!.isString()
    }

    override fun asString(): String? {
        lazilyDeserialize()
        return jsonValue!!.asString()
    }

    override fun isNumber(): Boolean {
        lazilyDeserialize()
        return jsonValue!!.isNumber()
    }

    override fun asNumber(): Number? {
        lazilyDeserialize()
        return jsonValue!!.asNumber()
    }

    override fun isBoolean(): Boolean {
        lazilyDeserialize()
        return jsonValue!!.isBoolean()
    }

    override fun asBoolean(): Boolean? {
        lazilyDeserialize()
        return jsonValue!!.asBoolean()
    }

    override fun isNull(): Boolean {
        lazilyDeserialize()
        return jsonValue!!.isNull()
    }

    override fun <T> toObject(targetType: Class<T?>?): T? {
        lazilyDeserialize()
        return jsonValue!!.toObject<T?>(targetType)
    }

    private fun lazilyDeserialize() {
        if (!this.isDeserialized) {
            synchronized(this) {
                if (!this.isDeserialized) {
                    jsonValue = parser.createJsonValue(unprocessedData)
                    unprocessedData.clear()
                }
            }
        }
    }

    /**
     * @return `true` if the data has been deserialized
     */
    val isDeserialized: Boolean
        get() = jsonValue != null
}
