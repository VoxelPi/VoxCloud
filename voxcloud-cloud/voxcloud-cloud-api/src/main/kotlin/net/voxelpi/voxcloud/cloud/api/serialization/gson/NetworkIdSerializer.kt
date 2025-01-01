package net.voxelpi.voxcloud.cloud.api.serialization.gson

import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import com.google.gson.JsonPrimitive
import com.google.gson.JsonSerializationContext
import com.google.gson.JsonSerializer
import net.voxelpi.voxcloud.cloud.api.CloudId
import java.lang.reflect.Type

public object NetworkIdSerializer : JsonSerializer<CloudId>, JsonDeserializer<CloudId> {

    override fun serialize(src: CloudId, typeOfSrc: Type, context: JsonSerializationContext): JsonElement {
        return JsonPrimitive(src.qualifier)
    }

    override fun deserialize(json: JsonElement, typeOfT: Type, context: JsonDeserializationContext): CloudId {
        return CloudId.Companion.fromQualifier(json.asString)
    }
}
