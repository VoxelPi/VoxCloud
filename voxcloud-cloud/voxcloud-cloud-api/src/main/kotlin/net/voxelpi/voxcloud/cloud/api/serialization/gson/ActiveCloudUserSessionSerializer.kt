package net.voxelpi.voxcloud.cloud.api.serialization.gson

import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.JsonSerializationContext
import com.google.gson.JsonSerializer
import net.voxelpi.voxcloud.cloud.api.user.session.CloudUserSession
import java.lang.reflect.Type
import java.net.InetAddress
import java.time.Instant

public object ActiveCloudUserSessionSerializer : JsonSerializer<CloudUserSession.Active>, JsonDeserializer<CloudUserSession.Active> {

    override fun serialize(session: CloudUserSession.Active, typeOfSrc: Type, context: JsonSerializationContext): JsonElement {
        return JsonObject().apply {
            addProperty("login_time", session.begin.epochSecond)
            addProperty("remote_address", session.remoteAddress.hostAddress)
        }
    }

    override fun deserialize(json: JsonElement, typeOfT: Type, context: JsonDeserializationContext): CloudUserSession.Active {
        require(json is JsonObject)
        val loginTime = Instant.ofEpochSecond(json.get("login_time").asLong)
        val remoteAddress = InetAddress.getByName(json.get("remote_address").asString)
        return CloudUserSession.Active(loginTime, remoteAddress)
    }
}
