package net.voxelpi.voxcloud.cloud.api.serialization.gson

import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import com.google.gson.JsonPrimitive
import com.google.gson.JsonSerializationContext
import com.google.gson.JsonSerializer
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import java.lang.reflect.Type

public object ProxyPlatformSerializer : JsonSerializer<InstancePlatform.Proxy>, JsonDeserializer<InstancePlatform.Proxy> {

    override fun serialize(src: InstancePlatform.Proxy, typeOfSrc: Type, context: JsonSerializationContext): JsonElement {
        return JsonPrimitive(src.id)
    }

    override fun deserialize(json: JsonElement, typeOfT: Type, context: JsonDeserializationContext): InstancePlatform.Proxy {
        return InstancePlatform.Proxy.fromId(json.asString) ?: throw IllegalArgumentException("Proxy platform \"${json.asString}\" does not exist")
    }
}
