package net.voxelpi.voxcloud.cloud.api.serialization.gson

import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.JsonSerializationContext
import com.google.gson.JsonSerializer
import net.voxelpi.voxcloud.cloud.api.util.ResourcePackService
import java.lang.reflect.Type

public object ResourcePackSourceSerializer : JsonSerializer<ResourcePackService.ResourcePackSource>, JsonDeserializer<ResourcePackService.ResourcePackSource> {

    override fun serialize(source: ResourcePackService.ResourcePackSource, typeOfSrc: Type, context: JsonSerializationContext): JsonElement {
        return JsonObject().apply {
            when (source) {
                is ResourcePackService.ResourcePackSource.Request -> {
                    addProperty("type", "request")
                    addProperty("service_url", source.serviceUrl)
                    addProperty("project_id", source.projectId)
                }
                is ResourcePackService.ResourcePackSource.Static -> {
                    addProperty("type", "static")
                    addProperty("url", source.url)
                    addProperty("sha1", source.sha1)
                }
            }
        }
    }

    override fun deserialize(json: JsonElement, typeOfT: Type, context: JsonDeserializationContext): ResourcePackService.ResourcePackSource {
        require(json is JsonObject)
        return when (val typeId = json["type"].asString) {
            "static" -> {
                val url = json["url"].asString!!
                val sha1 = json["sh1"].asString!!
                ResourcePackService.ResourcePackSource.Static(url, sha1)
            }
            "request" -> {
                val serviceUrl = json["service_url"].asString!!
                val projectId = json["project_id"].asString!!
                ResourcePackService.ResourcePackSource.Request(serviceUrl, projectId)
            }
            else -> {
                throw IllegalArgumentException("Invalid resource pack source type $typeId")
            }
        }
    }
}
