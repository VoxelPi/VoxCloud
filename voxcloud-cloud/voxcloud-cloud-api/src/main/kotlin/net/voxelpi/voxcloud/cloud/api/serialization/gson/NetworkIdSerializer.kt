package net.voxelpi.voxcloud.cloud.api.serialization.gson

import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import com.google.gson.JsonPrimitive
import com.google.gson.JsonSerializationContext
import com.google.gson.JsonSerializer
import net.voxelpi.voxcloud.cloud.api.NetworkId
import java.lang.reflect.Type

public object NetworkIdSerializer : JsonSerializer<NetworkId>, JsonDeserializer<NetworkId> {

    override fun serialize(src: NetworkId, typeOfSrc: Type, context: JsonSerializationContext): JsonElement {
        return JsonPrimitive(src.qualifier)
    }

    override fun deserialize(json: JsonElement, typeOfT: Type, context: JsonDeserializationContext): NetworkId {
        return NetworkId.Companion.fromQualifier(json.asString)
    }
}
