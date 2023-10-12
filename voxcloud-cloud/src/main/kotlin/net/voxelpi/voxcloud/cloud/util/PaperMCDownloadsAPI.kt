package net.voxelpi.voxcloud.cloud.util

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
import io.ktor.utils.io.core.isNotEmpty
import io.ktor.utils.io.core.readBytes
import java.nio.file.Path
import java.security.MessageDigest
import java.util.HexFormat

object PaperMCDownloadsAPI {

    private val logger = KotlinLogging.logger {}

    private val client = HttpClient(CIO) {
        install(ContentNegotiation) {
            gson {
                setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES)
            }
        }
    }

    /**
     * Queries the [ProjectInformation] of the given [project].
     */
    suspend fun projectInformation(project: Project): ProjectInformation {
        val response = client.get("https://api.papermc.io/v2/projects/${project.id}")
        check(response.status == HttpStatusCode.OK) { "Invalid response: ${response.status}"}
        return response.body()
    }

    /**
     * Queries the [ProjectVersionInformation] of the given [version] of the given [project].
     */
    suspend fun projectVersionInformation(project: Project, version: String): ProjectVersionInformation {
        val response = client.get("https://api.papermc.io/v2/projects/${project.id}/versions/$version")
        check(response.status == HttpStatusCode.OK) { "Invalid response: ${response.status}"}
        return response.body()
    }

    /**
     * Queries all available builds of the given [version] of the given [project].
     */
    suspend fun projectVersionBuilds(project: Project, version: String): ProjectVersionBuilds {
        val response = client.get("https://api.papermc.io/v2/projects/${project.id}/versions/$version/builds")
        check(response.status == HttpStatusCode.OK) { "Invalid response: ${response.status}"}
        return response.body()
    }

    /**
     * Queries the [ProjectVersionBuildInformation] of the given [build] and [version] of the given [project].
     */
    suspend fun projectVersionBuild(project: Project, version: String, build: Int): ProjectVersionBuildInformation {
        val response = client.get("https://api.papermc.io/v2/projects/${project.id}/versions/$version/builds/$build")
        check(response.status == HttpStatusCode.OK) { "Invalid response: ${response.status}"}
        return response.body()
    }

    /**
     * Downloads the given [download] from the given [build] and [version] of the given [project] into the given [directory].
     */
    suspend fun downloadProjectVersionBuild(project: Project, version: String, build: Int, download: ProjectBuildDownload, directory: Path) {
        val file = directory.resolve(download.name).toFile()
        val digest = MessageDigest.getInstance("SHA-256")

        // Download the file.
        client.prepareGet("https://api.papermc.io/v2/projects/${project.id}/versions/$version/builds/$build/downloads/${download.name}").execute { response ->
            check(response.status == HttpStatusCode.OK) { "Invalid response: ${response.status}"}
            val channel: ByteReadChannel = response.body()
            while (!channel.isClosedForRead) {
                val packet = channel.readRemaining(DEFAULT_BUFFER_SIZE.toLong())
                while (packet.isNotEmpty) {
                    val bytes = packet.readBytes()
                    file.appendBytes(bytes)
                    digest.update(bytes)
                }
            }
        }

        // Check the hash of the downloaded file.
        val hash = digest.digest()
        val sha256 = HexFormat.of().formatHex(hash)
        if (sha256 != download.sha256) {
            logger.error { "Download failed because of invalid hash. Expected: ${download.sha256} Actual: $sha256" }
            file.delete()
        }
    }

    @JvmRecord
    data class ProjectBuildChange(
        val commit: String,
        val summary: String,
        val message: String,
    )

    @JvmRecord
    data class ProjectBuildDownload(
        val name: String,
        val sha256: String,
    )

    @JvmRecord
    data class ProjectInformation(
        val projectId: String,
        val projectName: String,
        val versionGroups: List<String>,
        val versions: List<String>,
    )

    @JvmRecord
    data class ProjectVersionInformation(
        val projectId: String,
        val projectName: String,
        val version: String,
        val builds: List<Int>,
    )

    @JvmRecord
    data class ProjectVersionBuilds(
        val projectId: String,
        val projectName: String,
        val version: String,
        val builds: List<Build>,
    ) {

        @JvmRecord
        data class Build(
            val build: Int,
            val time: String,
            val channel: String,
            val promoted: Boolean,
            val changes: List<ProjectBuildChange>,
            val downloads: Map<String, ProjectBuildDownload>,
        )
    }

    @JvmRecord
    data class ProjectVersionBuildInformation(
        val projectId: String,
        val projectName: String,
        val version: String,
        val build: Int,
        val time: String,
        val channel: String,
        val promoted: Boolean,
        val changes: List<ProjectBuildChange>,
        val downloads: Map<String, ProjectBuildDownload>,
    )

    enum class Project(val id: String) {
        FOLIA("folia"),
        PAPER("paper"),
        VELOCITY("velocity"),
    }
}
