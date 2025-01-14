package net.voxelpi.voxcloud.controller.util

import com.google.gson.FieldNamingPolicy
import com.google.gson.GsonBuilder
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
import java.util.HexFormat
import kotlin.io.path.ExperimentalPathApi
import kotlin.io.path.createDirectories
import kotlin.io.path.createDirectory
import kotlin.io.path.deleteRecursively
import kotlin.io.path.notExists
import kotlin.io.path.readText
import kotlin.io.path.writeText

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
    suspend fun projectInformation(project: String): ProjectInformation {
        val response = client.get("https://api.papermc.io/v2/projects/$project")
        check(response.status == HttpStatusCode.OK) { "Invalid response: ${response.status}" }
        return response.body()
    }

    /**
     * Queries the [ProjectVersionInformation] of the given [version] of the given [project].
     */
    suspend fun projectVersionInformation(project: String, version: String): ProjectVersionInformation {
        val response = client.get("https://api.papermc.io/v2/projects/$project/versions/$version")
        check(response.status == HttpStatusCode.OK) { "Invalid response: ${response.status}" }
        return response.body()
    }

    /**
     * Queries all available builds of the given [version] of the given [project].
     */
    suspend fun projectVersionBuilds(project: String, version: String): Collection<ProjectVersionBuildInformation> {
        val response = client.get("https://api.papermc.io/v2/projects/$project/versions/$version/builds")
        check(response.status == HttpStatusCode.OK) { "Invalid response: ${response.status}" }
        val info: ProjectVersionBuilds = response.body()
        return info.builds.map {
            ProjectVersionBuildInformation(
                info.projectId,
                info.projectName,
                info.version,
                it.build,
                it.time,
                it.channel,
                it.promoted,
                it.changes,
                it.downloads,
            )
        }
    }

    /**
     * Queries the [ProjectVersionBuildInformation] of the given [build] and [version] of the given [project].
     */
    suspend fun projectVersionBuild(project: String, version: String, build: Int): ProjectVersionBuildInformation {
        val response = client.get("https://api.papermc.io/v2/projects/$project/versions/$version/builds/$build")
        check(response.status == HttpStatusCode.OK) { "Invalid response: ${response.status}" }
        return response.body()
    }

    /**
     * Downloads the given [download] from the given [build] and [version] of the given [project] into the given [directory].
     */
    suspend fun downloadProjectVersionBuild(project: String, version: String, build: Int, download: ProjectBuildDownload, directory: Path) {
        val file = directory.resolve("${project}.jar").toFile()
        val digest = MessageDigest.getInstance("SHA-256")

        // Download the file.
        client.prepareGet("https://api.papermc.io/v2/projects/$project/versions/$version/builds/$build/downloads/${download.name}").execute { response ->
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

        // Check the hash of the downloaded file.
        val hash = digest.digest()
        val sha256 = HexFormat.of().formatHex(hash)
        if (sha256 != download.sha256) {
            logger.error { "Download failed because of invalid hash. Expected: ${download.sha256} Actual: $sha256" }
            file.delete()
        }
    }

    suspend fun installLatestVersion(project: String, version: String, channels: Set<String> = setOf(Channels.DEFAULT), download: String, directory: Path): ProjectVersionBuildInformation? {
        val builds = projectVersionBuilds(project, version)
        val latest = builds.filter { it.channel in channels }.maxByOrNull { it.build }
        if (latest == null) {
            logger.error { "No builds are available for $project $version in the channels $channels" }
            return null
        }

        val buildFile = directory.resolve("build.json")
        if (buildFile.notExists()) {
            directory.createDirectories()
            logger.info { "No existing build file found, downloading latest build of $project version $version." }
            installVersion(latest, download, directory)
            return latest
        }

        // Load the existing build information from disk.
        val gson = GsonBuilder().apply {
            setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES)
            setPrettyPrinting()
        }.create()
        val current = try {
            gson.fromJson(buildFile.readText(), ProjectVersionBuildInformation::class.java)
        } catch (exception: Exception) {
            logger.error { "Unable to read existing build info, downloading latest build of $project version $version." }
            installVersion(latest, download, directory)
            return latest
        }

        // Check if the builds are of the same version.
        if (current.version != version) {
            logger.info { "Existing build is of a different version, downloading latest build of $project version $version. (Exising version: ${current.version})" }
            installVersion(latest, download, directory)
            return latest
        }

        // Check if the latest build is already installed.
        if (current.build >= latest.build) {
            logger.info { "The latest build of $project version $version is already installed (build ${current.build}). Skipping download." }
            return current
        }

        // Collect changes
        val changes = builds.asSequence()
            .filter { it.build > current.build }
            .sortedByDescending { it.build }
            .map { it.changes }
            .flatten()
            .map { it.summary }
            .toList()

        logger.info { "There have been ${changes.size} updates to $project version $version:" }
        for (change in changes) {
            logger.info { "  - $change" }
        }
        installVersion(latest, download, directory)
        return latest
    }

    @OptIn(ExperimentalPathApi::class)
    private suspend fun installVersion(build: ProjectVersionBuildInformation, downloadId: String, directory: Path) {
        val download = build.downloads[downloadId] ?: throw IllegalArgumentException("Unknown download \"$downloadId\"")

        directory.deleteRecursively()
        directory.createDirectory()

        // Download the build.
        downloadProjectVersionBuild(build.projectId, build.version, build.build, download, directory)

        // Save the build information to disk.
        val gson = GsonBuilder().apply {
            setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES)
            setPrettyPrinting()
        }.create()
        val buildFile = directory.resolve("build.json")
        buildFile.writeText(gson.toJson(build))
        logger.info { "Installed the latest build of ${build.projectId} ${build.version} (build ${build.build})" }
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

    object Projects {
        const val FOLIA = "folia"
        const val PAPER = "paper"
        const val VELOCITY = "velocity"
    }

    object Channels {
        const val DEFAULT = "default"
        const val EXPERIMENTAL = "experimental"
    }

    @JvmRecord
    data class ProjectSoftware(
        val project: String,
        val version: String,
        val download: String,
    )
}
