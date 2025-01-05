package net.voxelpi.voxcloud.cloud.util

import com.google.gson.JsonObject
import com.google.gson.JsonParser
import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpStatusCode
import net.voxelpi.mclib.api.profile.MinecraftProfile
import net.voxelpi.mclib.api.profile.MinecraftProfileProperty
import net.voxelpi.mclib.api.profile.MinecraftProfileSnapshot
import java.io.IOException
import java.time.Instant
import java.util.UUID
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid
import kotlin.uuid.toJavaUuid
import kotlin.uuid.toKotlinUuid

/**
 * A wrapper for the MojangAPI. For more information see https://minecraft.wiki/w/Mojang_API.
 */
object MojangAPI {

    /**
     * Client that is used to query the mojang api.
     */
    private val client: HttpClient by lazy { HttpClient(CIO) }

    /**
     * Gets the uniqueId of the player with the given [username].
     * If no player with that username exists, null is returned.
     */
    suspend fun uniqueIdFromUsername(username: String): Result<UniqueIdAndUsername?> {
        // Send request.
        val response = client.get("https://api.mojang.com/users/profiles/minecraft/$username")
        if (response.status == HttpStatusCode.NotFound) {
            return Result.success(null)
        }
        if (response.status != HttpStatusCode.OK) {
            return Result.failure(IOException("Invalid response code from mojang server: ${response.status}"))
        }

        // Parse response.
        return runCatching {
            val serializedData = JsonParser.parseString(response.bodyAsText()).asJsonObject
            val uniqueId = parseUUIDFromStringWithoutDashes(serializedData["id"].asString)
            val username = serializedData["name"].asString
            UniqueIdAndUsername(uniqueId, username)
        }
    }

    /**
     * Gets the [MinecraftProfile] of the player with the given [uniqueId].
     * If no player with that unique id exists, null is returned.
     */
    suspend fun minecraftProfileFromUniqueId(uniqueId: UUID): Result<MinecraftProfileSnapshot?> {
        // Send request.
        val serializedUniqueId = uniqueId.toStringWithoutDashes()
        return minecraftProfileFromSerializedUniqueId(serializedUniqueId)
    }

    /**
     * Gets the [MinecraftProfile] of the player with the given [username].
     * If no player with that username exists, null is returned.
     */
    suspend fun minecraftProfileFromUsername(username: String): Result<MinecraftProfileSnapshot?> {
        // Send request for unique id.
        val response = client.get("https://api.mojang.com/users/profiles/minecraft/$username")
        if (response.status == HttpStatusCode.NotFound) {
            return Result.success(null)
        }
        if (response.status != HttpStatusCode.OK) {
            return Result.failure(IOException("Invalid response code from mojang server: ${response.status}"))
        }

        // Parse response.
        val serializedUniqueId = runCatching {
            val serializedData = JsonParser.parseString(response.bodyAsText()).asJsonObject
            serializedData["id"].asString
        }.getOrElse { return Result.failure(it) }

        // Request profile.
        return minecraftProfileFromSerializedUniqueId(serializedUniqueId)
    }

    /**
     * Gets the [MinecraftProfile] of the player with the given [serializedUniqueId].
     * If no player with that unique id exists, null is returned.
     */
    private suspend fun minecraftProfileFromSerializedUniqueId(serializedUniqueId: String): Result<MinecraftProfileSnapshot?> {
        // Send request.
        val response = client.get("https://sessionserver.mojang.com/session/minecraft/profile/$serializedUniqueId?unsigned=false")
        if (response.status == HttpStatusCode.NoContent) {
            return Result.success(null)
        }
        if (response.status != HttpStatusCode.OK) {
            return Result.failure(IOException("Invalid response code from mojang server: ${response.status}"))
        }

        // Parse response.
        return runCatching {
            val serializedData = JsonParser.parseString(response.bodyAsText()).asJsonObject
            val uniqueId = parseUUIDFromStringWithoutDashes(serializedData["id"].asString)
            val username = serializedData["name"].asString
            val properties = serializedData["properties"].asJsonArray.map { serializedProperty ->
                require(serializedProperty is JsonObject) { "Invalid profile property. Must be a json object." }
                val name = serializedProperty["name"].asString
                val value = serializedProperty["value"].asString
                val signature = serializedProperty["signature"]?.asString
                MinecraftProfileProperty(name, value, signature)
            }
            MinecraftProfileSnapshot(MinecraftProfile(uniqueId, username, properties), Instant.now())
        }
    }

    /**
     * Converts the [UUID] to a string without dashes.
     */
    @OptIn(ExperimentalUuidApi::class)
    private fun UUID.toStringWithoutDashes(): String {
        return toKotlinUuid().toHexString()
    }

    /**
     * Converts the given [value] without dashes to a [UUID].
     */
    @OptIn(ExperimentalUuidApi::class)
    private fun parseUUIDFromStringWithoutDashes(value: String): UUID {
        return Uuid.parseHex(value).toJavaUuid()
    }

    /**
     * Stores a uniqueId and a username.
     */
    @JvmRecord
    data class UniqueIdAndUsername(
        val uniqueId: UUID,
        val username: String,
    )
}
