package net.voxelpi.voxcloud.controller.api.serialization.gson

import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.JsonSerializationContext
import com.google.gson.JsonSerializer
import net.voxelpi.voxcloud.controller.api.artifact.InstallationStep
import java.lang.reflect.Type
import kotlin.reflect.jvm.javaType
import kotlin.reflect.typeOf

public object InstallationStepSerializer : JsonSerializer<InstallationStep>, JsonDeserializer<InstallationStep> {

    override fun serialize(src: InstallationStep, typeOfSrc: Type, context: JsonSerializationContext): JsonElement {
        val result = JsonObject()

        when (src) {
            is InstallationStep.Process -> {
                result.addProperty("type", "process")
                result.add("command", context.serialize(src.command))
                result.add("environment", context.serialize(src.environment))
            }
        }

        return result
    }

    override fun deserialize(json: JsonElement, typeOfT: Type, context: JsonDeserializationContext): InstallationStep {
        when (val type = json.asJsonObject.get("type").asString) {
            "process" -> {
                val command = context.deserialize<List<String>>(json.asJsonObject.get("command").asJsonArray, typeOf<List<String>>().javaType)
                val environment = context.deserialize<Map<String, String>>(json.asJsonObject.get("environment").asJsonObject, typeOf<Map<String, String>>().javaType)
                return InstallationStep.Process(command, environment)
            }
            else -> throw IllegalArgumentException("Invalid installation step type: '$type'")
        }
    }
}
