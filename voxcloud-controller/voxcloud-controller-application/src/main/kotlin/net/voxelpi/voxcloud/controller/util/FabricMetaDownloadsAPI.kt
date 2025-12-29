package net.voxelpi.voxcloud.controller.util

import com.google.gson.FieldNamingPolicy
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.UserAgent
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.request.prepareGet
import io.ktor.http.ContentDisposition
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.serialization.gson.gson
import io.ktor.utils.io.ByteReadChannel
import io.ktor.utils.io.readRemaining
import kotlinx.io.readByteArray
import net.voxelpi.voxcloud.VoxCloudBuildParameters
import net.voxelpi.voxcloud.cloud.api.serialization.gson.InstantSerializer
import java.nio.file.Path
import java.time.Instant
import kotlin.io.path.deleteIfExists
import kotlin.io.path.div
import kotlin.io.path.isDirectory

object FabricMetaDownloadsAPI {

    private val client = HttpClient(CIO) {
        install(ContentNegotiation) {
            gson {
                registerTypeAdapter(Instant::class.java, InstantSerializer)
                setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES)
            }
        }
        install(UserAgent) {
            agent = "voxelpi/voxcloud/${VoxCloudBuildParameters.VERSION} (contact@voxelpi.net)"
        }
    }

    /**
     * Get a list of all game versions.
     */
    suspend fun gameVersions(): List<GameVersionInfo> {
        val response = client.get("https://meta.fabricmc.net/v2/versions/game")
        check(response.status == HttpStatusCode.OK) { "Invalid response: ${response.status}" }
        return response.body<List<GameVersionInfo>>()
    }

    /**
     * Get a list of all loader versions.
     */
    suspend fun loaderVersions(): List<LoaderVersionInfo> {
        val response = client.get("https://meta.fabricmc.net/v2/versions/loader")
        check(response.status == HttpStatusCode.OK) { "Invalid response: ${response.status}" }
        return response.body<List<LoaderVersionInfo>>()
    }

    /**
     * Get a list of all installer versions.
     */
    suspend fun installerVersions(): List<InstallerVersionInfo> {
        val response = client.get("https://meta.fabricmc.net/v2/versions/installer")
        check(response.status == HttpStatusCode.OK) { "Invalid response: ${response.status}" }
        return response.body<List<InstallerVersionInfo>>()
    }

    /**
     * Downloads the fabric launcher for the dedicated minecraft server.
     *
     * @param gameVersion The game version.
     * @param loaderVersion The loader version.
     * @param installerVersion The installer version.
     * @param destination Where the launcher should be installed.
     *
     * @return Path to the installed launcher, or null if the given version doesn't exist.
     */
    suspend fun downloadServerLauncher(
        gameVersion: String,
        loaderVersion: String,
        installerVersion: String,
        destination: Path,
    ): Result<Path> = runCatching {
        client.prepareGet("https://meta.fabricmc.net/v2/versions/loader/$gameVersion/$loaderVersion/$installerVersion/server/jar").execute { response ->
            if (response.status == HttpStatusCode.NotFound) {
                throw IllegalStateException("Download does not exist.")
            }
            check(response.status == HttpStatusCode.OK) { "Invalid response: ${response.status}" }

            val path = if (destination.isDirectory()) {
                val disposition = response.headers[HttpHeaders.ContentDisposition] ?: throw IllegalStateException("Missing Content-Disposition")
                val cd = ContentDisposition.parse(disposition)
                val filename = cd.parameter(ContentDisposition.Parameters.FileName) ?: cd.parameter(ContentDisposition.Parameters.FileNameAsterisk) ?: "fabric-server.jar"
                destination / filename
            } else {
                destination
            }
            path.deleteIfExists()
            val file = path.toFile()

            val channel: ByteReadChannel = response.body()
            while (!channel.isClosedForRead) {
                val packet = channel.readRemaining(DEFAULT_BUFFER_SIZE.toLong())
                while (!packet.exhausted()) {
                    val bytes = packet.readByteArray()
                    file.appendBytes(bytes)
                }
            }

            path
        }
    }

    @JvmRecord
    data class GameVersionInfo(
        val version: String,
        val stable: Boolean,
    )

    @JvmRecord
    data class LoaderVersionInfo(
        val separator: String,
        val build: Int,
        val maven: String,
        val version: String,
        val stable: Boolean,
    )

    @JvmRecord
    data class InstallerVersionInfo(
        val url: String,
        val maven: String,
        val version: String,
        val stable: Boolean,
    )
}
