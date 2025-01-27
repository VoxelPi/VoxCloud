@file:OptIn(ExperimentalLettuceCoroutinesApi::class)

package net.voxelpi.voxcloud.cloud.api.cache

import com.google.gson.JsonElement
import io.lettuce.core.ExperimentalLettuceCoroutinesApi
import io.lettuce.core.api.coroutines.RedisCoroutinesCommands
import io.lettuce.core.json.JsonArray
import io.lettuce.core.json.JsonObject
import io.lettuce.core.json.JsonPath
import io.lettuce.core.json.JsonValue
import io.lettuce.core.json.arguments.JsonGetArgs
import io.lettuce.core.json.arguments.JsonSetArgs
import net.voxelpi.voxcloud.cloud.api.cache.json.GsonJsonArray
import net.voxelpi.voxcloud.cloud.api.cache.json.GsonJsonObject
import net.voxelpi.voxcloud.cloud.api.cache.json.GsonJsonValue
import net.voxelpi.voxcloud.cloud.api.cache.json.UnprocessedJsonValue

public fun JsonValue.gsonElement(): JsonElement {
    if (this is UnprocessedJsonValue) {
        return (this.get() as GsonJsonValue).json
    }
    return (this as GsonJsonValue).json
}

public fun JsonObject.gsonObject(): com.google.gson.JsonObject {
    return (this as GsonJsonObject).json
}

public fun JsonArray.gsonArray(): com.google.gson.JsonArray {
    return (this as GsonJsonArray).json
}

public fun JsonElement.redisJsonValue(): GsonJsonValue {
    return GsonJsonValue.wrap(this)
}

public fun com.google.gson.JsonObject.redisJsonObject(): GsonJsonObject {
    return GsonJsonObject(this)
}

public fun com.google.gson.JsonArray.redisJsonArray(): GsonJsonArray {
    return GsonJsonArray(this)
}

/**
 * Sets the JSON value at a given [JsonPath] in the JSON document using defaults for the [JsonSetArgs].
 * <p>
 * For new Redis keys the path must be the root. For existing keys, when the entire path exists, the value that it contains
 * is replaced with the JSON value. For existing keys, when the path exists, except for the last element, a new child is
 * added with the JSON value.
 * <p>
 * Adds a key (with its respective value) to a JSON Any (in a RedisJSON data type key) only if it is the last child in
 * the path, or it is the parent of a new child being added in the path. Optional arguments NX and XX modify this behavior
 * for both new RedisJSON data type keys and the JSON Any keys in them.
 *
 * @param key the key holding the JSON document.
 * @param jsonPath the [JsonPath] pointing to the value(s) where we want to set the value.
 * @param value the [JsonElement] to set.
 * @return String "OK" if the set was successful, null if the [JsonSetArgs] conditions are not met.
 */
public suspend fun RedisCoroutinesCommands<String, String>.gsonSet(key: String, jsonPath: JsonPath, value: JsonElement): String? {
    return jsonSet(key, jsonPath, GsonJsonValue.wrap(value))
}

/**
 * Sets the JSON value at a given [JsonPath] in the JSON document.
 * <p>
 * For new Redis keys, the path must be the root. For existing keys, when the entire path exists, the value that it contains
 * is replaced with the JSON value. For existing keys, when the path exists, except for the last element, a new child is
 * added with the JSON value.
 * <p>
 * Adds a key (with its respective value) to a JSON Any (in a RedisJSON data type key) only if it is the last child in
 * the path, or it is the parent of a new child being added in the path. Optional arguments NX and XX modify this behavior
 * for both new RedisJSON data type keys and the JSON Any keys in them.
 *
 * @param key the key holding the JSON document.
 * @param jsonPath the [JsonPath] pointing to the value(s) where we want to set the value.
 * @param value the [JsonElement] to set.
 * @param options the [JsonSetArgs] the options for setting the value.
 * @return String "OK" if the set was successful, null if the [JsonSetArgs] conditions are not met.
 */
public suspend fun RedisCoroutinesCommands<String, String>.gsonSet(key: String, jsonPath: JsonPath, value: JsonElement, options: JsonSetArgs): String? {
    return jsonSet(key, jsonPath, GsonJsonValue.wrap(value), options)
}

/**
 * Return the value at the specified path in JSON serialized form. Uses defaults for the [JsonGetArgs].
 * <p>
 * When using a single JSONPath, the root of the matching values is a JSON string with a top-level array of serialized JSON
 * value. In contrast, a legacy path returns a single value.
 * <p>
 * When using multiple JSONPath arguments, the root of the matching values is a JSON string with a top-level object, with
 * each object value being a top-level array of serialized JSON value. In contrast, if all paths are legacy paths, each
 * object value is a single serialized JSON value. If there are multiple paths that include both legacy path and JSONPath,
 * the returned value conforms to the JSONPath version (an array of values).
 *
 * @param key the key holding the JSON document.
 * @param jsonPaths the [JsonPath]s to use to identify the values to get.
 * @return JsonValue the value at path in JSON serialized form, or null if the path does not exist.
 */
public suspend fun RedisCoroutinesCommands<String, String>.gsonGet(key: String, vararg jsonPaths: JsonPath): List<JsonElement> {
    return jsonGet(key, *jsonPaths).map { it.gsonElement() }
}

/**
 * Return the value at the specified path in JSON serialized form.
 * <p>
 * When using a single JSONPath, the root of the matching values is a JSON string with a top-level array of serialized JSON
 * value. In contrast, a legacy path returns a single value.
 * <p>
 * When using multiple JSONPath arguments, the root of the matching values is a JSON string with a top-level object, with
 * each object value being a top-level array of serialized JSON value. In contrast, if all paths are legacy paths, each
 * object value is a single serialized JSON value. If there are multiple paths that include both legacy path and JSONPath,
 * the returned value conforms to the JSONPath version (an array of values).
 *
 * @param key the key holding the JSON document.
 * @param options the [JsonGetArgs] to use.
 * @param jsonPaths the [JsonPath]s to use to identify the values to get.
 * @return JsonValue the value at path in JSON serialized form, or null if the path does not exist.
 */
public suspend fun RedisCoroutinesCommands<String, String>.gsonGet(key: String, options: JsonGetArgs, vararg jsonPaths: JsonPath): List<JsonElement> {
    return jsonGet(key, options, *jsonPaths).map { it.gsonElement() }
}
