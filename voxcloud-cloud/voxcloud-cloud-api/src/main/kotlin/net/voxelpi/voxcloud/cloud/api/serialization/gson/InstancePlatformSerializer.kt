package net.voxelpi.voxcloud.cloud.api.serialization.gson

import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import com.google.gson.JsonPrimitive
import com.google.gson.JsonSerializationContext
import com.google.gson.JsonSerializer
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import java.lang.reflect.Type

public object InstancePlatformSerializer : JsonSerializer<InstancePlatform>, JsonDeserializer<InstancePlatform> {

    override fun serialize(src: InstancePlatform, typeOfSrc: Type, context: JsonSerializationContext): JsonElement {
        return JsonPrimitive(src.id)
    }

    override fun deserialize(json: JsonElement, typeOfT: Type, context: JsonDeserializationContext): InstancePlatform {
        return InstancePlatform.fromId(json.asString) ?: throw IllegalArgumentException("Instance platform \"${json.asString}\" does not exist")
    }
}
