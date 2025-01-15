package net.voxelpi.voxcloud.controller.util

import com.google.gson.FieldNamingPolicy
import io.github.oshai.kotlinlogging.KotlinLogging
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.request.prepareGet
import io.ktor.http.HttpStatusCode
import io.ktor.serialization.gson.gson
import io.ktor.utils.io.ByteReadChannel
import io.ktor.utils.io.readRemaining
import kotlinx.io.readByteArray
import java.nio.file.Path
import java.security.MessageDigest

object FabricMCDownloadsAPI {

    private val logger = KotlinLogging.logger {}

    private val client = HttpClient(CIO) {
        install(ContentNegotiation) {
            gson {
                setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES)
            }
        }
    }

    suspend fun gameVersions(): List<GameVersion> {
        val response = client.get("https://meta.fabricmc.net/v2/versions/game")
        check(response.status == HttpStatusCode.OK) { "Invalid response: ${response.status}" }
        return response.body()
    }

    suspend fun downloadFabricServer(gameVersion: String, loaderVersion: String, installerVersion: String, destination: Path) {
        val file = destination.resolve("fabric-server.jar").toFile()
        val digest = MessageDigest.getInstance("SHA-256")

        client.prepareGet("https://meta.fabricmc.net/v2/versions/loader/$gameVersion/$loaderVersion/$installerVersion/server/jar").execute { response ->
            check(response.status == HttpStatusCode.OK) { "Invalid response: ${response.status}" }
            val channel: ByteReadChannel = response.body()
            while (!channel.isClosedForRead) {
                val packet = channel.readRemaining(DEFAULT_BUFFER_SIZE.toLong())
                while (!packet.exhausted()) {
                    val bytes = packet.readByteArray()
                    file.appendBytes(bytes)
                    digest.update(bytes)
                }
            }
        }
    }

    @JvmRecord
    data class GameVersion(
        val version: String,
        val stable: Boolean,
    )
}
