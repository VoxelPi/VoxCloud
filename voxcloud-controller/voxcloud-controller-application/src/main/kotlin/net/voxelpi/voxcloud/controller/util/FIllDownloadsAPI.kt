package net.voxelpi.voxcloud.controller.util

import com.google.gson.FieldNamingPolicy
import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.UserAgent
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.prepareGet
import io.ktor.http.HttpStatusCode
import io.ktor.serialization.gson.gson
import io.ktor.utils.io.ByteReadChannel
import io.ktor.utils.io.readRemaining
import kotlinx.io.readByteArray
import net.voxelpi.voxcloud.VoxCloudBuildParameters
import java.lang.reflect.Type
import java.nio.file.Path
import java.security.MessageDigest
import java.time.Instant
import java.util.HexFormat
import kotlin.io.path.deleteIfExists
import kotlin.io.path.isDirectory

object FIllDownloadsAPI {

    private val client = HttpClient(CIO) {
        install(ContentNegotiation) {
            gson {
                registerTypeAdapter(Instant::class.java, InstantDeserializer)
                setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES)
            }
        }
        install(UserAgent) {
            agent = "voxcloud/${VoxCloudBuildParameters.VERSION} (contact@voxelpi.net)"
        }
    }

    /**
     * Get a list of all projects.
     */
    suspend fun projects(): List<ProjectInfo> {
        val response = client.get("https://fill.papermc.io/v3/projects")
        check(response.status == HttpStatusCode.OK) { "Invalid response: ${response.status}" }
        return response.body<ProjectInfoList>().projects
    }

    /**
     * Get details of the given [project].
     *
     * @param project The id of the project.
     */
    suspend fun project(project: String): ProjectInfo? {
        val response = client.get("https://fill.papermc.io/v3/projects/${project}")
        if (response.status == HttpStatusCode.NotFound) {
            return null
        }
        check(response.status == HttpStatusCode.OK) { "Invalid response: ${response.status}" }
        return response.body<ProjectInfo>()
    }

    /**
     * Get a list of versions for the given project.
     *
     * @param project The id of the project.
     */
    suspend fun projectVersions(project: String): List<ProjectVersionInfo> {
        val response = client.get("https://fill.papermc.io/v3/projects/${project}/versions")
        if (response.status == HttpStatusCode.NotFound) {
            return emptyList()
        }
        check(response.status == HttpStatusCode.OK) { "Invalid response: ${response.status}" }
        return response.body<ProjectVersionInfoList>().versions
    }

    /**
     * Get details of the given version of the given project.
     *
     * @param project The id of the project.
     * @param version The id of the version.
     */
    suspend fun projectVersion(project: String, version: String): ProjectVersionInfo? {
        val response = client.get("https://fill.papermc.io/v3/projects/${project}/versions/${version}")
        if (response.status == HttpStatusCode.NotFound) {
            return null
        }
        check(response.status == HttpStatusCode.OK) { "Invalid response: ${response.status}" }
        return response.body<ProjectVersionInfo>()
    }

    /**
     * Get a list of builds for the given version of the given project.
     *
     * @param project The id of the project.
     * @param version The id of the version.
     * @param channels The channels that should be filtered. Empty means no filter.
     */
    suspend fun projectVersionBuilds(project: String, version: String, channels: Set<Channel> = emptySet()): List<ProjectVersionBuild> {
        val response = client.get("https://fill.papermc.io/v3/projects/${project}/versions/${version}/builds") {
            for (channel in channels) {
                parameter("channel", channel.name)
            }
        }
        if (response.status == HttpStatusCode.NotFound) {
            return emptyList()
        }
        check(response.status == HttpStatusCode.OK) { "Invalid response: ${response.status}" }
        return response.body<List<ProjectVersionBuild>>()
    }

    /**
     * Get details of the given build of the given version of the given project.
     *
     * @param project The id of the project.
     * @param version The id of the version.
     * @param build The id of the build.
     */
    suspend fun projectVersionBuild(project: String, version: String, build: Int): ProjectVersionBuild? {
        val response = client.get("https://fill.papermc.io/v3/projects/${project}/versions/${version}/builds/${build}")
        if (response.status == HttpStatusCode.NotFound) {
            return null
        }
        check(response.status == HttpStatusCode.OK) { "Invalid response: ${response.status}" }
        return response.body<ProjectVersionBuild>()
    }

    /**
     * Get details of the latest build of the given version of the given project.
     *
     * @param project The id of the project.
     * @param version The id of the version.
     */
    suspend fun projectVersionLatestBuild(project: String, version: String): ProjectVersionBuild? {
        val response = client.get("https://fill.papermc.io/v3/projects/${project}/versions/${version}/builds/latest")
        if (response.status == HttpStatusCode.NotFound) {
            return null
        }
        check(response.status == HttpStatusCode.OK) { "Invalid response: ${response.status}" }
        return response.body<ProjectVersionBuild>()
    }

    /**
     * Download the given [download] to the given [path].
     *
     * @param download The build download that should be downloaded.
     * @param path The path at which the download should be downloaded.
     */
    suspend fun downloadProjectVersionBuild(download: ProjectVersionBuild.Download, path: Path) {
        val file = if (path.isDirectory()) {
            path.resolve(download.name).toFile()
        } else {
            path.deleteIfExists()
            path.toFile()
        }

        // Download the file.
        val digest = MessageDigest.getInstance("SHA-256")
        client.prepareGet(download.url).execute { response ->
            if (response.status == HttpStatusCode.NotFound) {
                throw IllegalStateException("Download does not exist.")
            }
            check(response.status == HttpStatusCode.OK) { "Invalid response: ${response.status}" }

            val channel: ByteReadChannel = response.body()
            while (!channel.isClosedForRead) {
                val chunk = channel.readRemaining(DEFAULT_BUFFER_SIZE.toLong())
                while (!chunk.exhausted()) {
                    val bytes = chunk.readByteArray()
                    file.appendBytes(bytes)
                    digest.update(bytes)
                }
            }
        }

        // Check the hash of the downloaded file.
        download.checksums["sha256"]?.let { expectedHash ->
            val hash = digest.digest()
            val actualHash = HexFormat.of().formatHex(hash)
            if (actualHash != expectedHash) {
                file.delete()
                throw IllegalStateException("Download has invalid hash: Expected $expectedHash, actual $actualHash")
            }
        }
    }

    @JvmRecord
    data class Project(
        val id: String,
        val name: String,
    )

    @JvmRecord
    data class ProjectInfo(
        val project: Project,
        val versions: Map<String, List<String>>,
    )

    @JvmRecord
    private data class ProjectInfoList(
        val projects: List<ProjectInfo>,
    )

    @JvmRecord
    data class ProjectVersion(
        val id: String,
        val support: SupportInfo,
        val java: JavaInfo,
    ) {

        @JvmRecord
        data class SupportInfo(
            val status: String,
        )

        @JvmRecord
        data class JavaInfo(
            val flags: Map<String, List<String>>,
            val version: VersionInfo,
        ) {

            @JvmRecord
            data class VersionInfo(
                val minimum: Int,
            )
        }
    }

    @JvmRecord
    data class ProjectVersionInfo(
        val version: ProjectVersion,
        val builds: List<Int>,
    )

    @JvmRecord
    private data class ProjectVersionInfoList(
        val versions: List<ProjectVersionInfo>,
    )

    enum class Channel {
        ALPHA,
        BETA,
        STABLE,
        RECOMMENDED,
    }

    @JvmRecord
    data class ProjectVersionBuild(
        val id: String,
        val time: Instant,
        val channel: Channel,
        val commits: List<Commit>,
        val downloads: Map<String, Download>,
    ) {

        @JvmRecord
        data class Commit(
            val sha: String,
            val time: Instant,
            val message: String,
        )

        @JvmRecord
        data class Download(
            val name: String,
            val checksums: Map<String, String>,
            val size: Long,
            val url: String,
        )
    }

    private object InstantDeserializer : JsonDeserializer<Instant> {

        override fun deserialize(json: JsonElement, typeOfT: Type, context: JsonDeserializationContext): Instant {
            return Instant.parse(json.asString)
        }
    }
}
