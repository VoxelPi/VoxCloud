package net.voxelpi.voxcloud.cloud.api.serialization.gson

import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import com.google.gson.JsonPrimitive
import com.google.gson.JsonSerializationContext
import com.google.gson.JsonSerializer
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import java.lang.reflect.Type

public object ServerPlatformSerializer : JsonSerializer<InstancePlatform.Server>, JsonDeserializer<InstancePlatform.Server> {

    override fun serialize(src: InstancePlatform.Server, typeOfSrc: Type, context: JsonSerializationContext): JsonElement {
        return JsonPrimitive(src.id)
    }

    override fun deserialize(json: JsonElement, typeOfT: Type, context: JsonDeserializationContext): InstancePlatform.Server {
        return InstancePlatform.Server.fromId(json.asString) ?: throw IllegalArgumentException("Server platform \"${json.asString}\" does not exist")
    }
}
