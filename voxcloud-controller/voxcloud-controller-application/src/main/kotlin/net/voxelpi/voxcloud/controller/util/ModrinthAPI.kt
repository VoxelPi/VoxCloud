package net.voxelpi.voxcloud.controller.util

import com.google.gson.FieldNamingPolicy
import com.google.gson.GsonBuilder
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
import net.voxelpi.voxcloud.cloud.api.serialization.gson.InstantSerializer
import java.lang.reflect.Type
import java.nio.file.Path
import java.security.MessageDigest
import java.time.Instant
import java.util.HexFormat
import kotlin.compareTo
import kotlin.enums.enumEntries
import kotlin.io.path.deleteIfExists
import kotlin.io.path.isDirectory

object ModrinthAPI {

    private val client = HttpClient(CIO) {
        install(ContentNegotiation) {
            gson {
                registerTypeAdapter(Instant::class.java, InstantSerializer)
                registerEnumIdTypeAdapter<ProjectSupport>()
                registerEnumIdTypeAdapter<ProjectStatus>()
                registerEnumIdTypeAdapter<ProjectType>()
                registerEnumIdTypeAdapter<ProjectMonetizationStatus>()
                registerEnumIdTypeAdapter<VersionStatus>()
                registerEnumIdTypeAdapter<VersionType>()
                registerEnumIdTypeAdapter<VersionDependencyType>()
                registerEnumIdTypeAdapter<VersionFileType>()
                setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES)
            }
        }
        install(UserAgent) {
            agent = "voxelpi/voxcloud/${VoxCloudBuildParameters.VERSION} (contact@voxelpi.net)"
        }
    }

    /**
     * Get information about a project.
     *
     * @param project The id or slug of the project.
     */
    suspend fun project(project: String): ProjectInfo? {
        val response = client.get("https://api.modrinth.com/v2/project/${project}")
        if (response.status == HttpStatusCode.NotFound) {
            return null
        }
        check(response.status == HttpStatusCode.OK) { "Invalid response: ${response.status}" }
        return response.body<ProjectInfo>()
    }

    /**
     * Get a project version.
     *
     * @param version The id of the version.
     */
    suspend fun projectVersion(version: String): VersionInfo? {
        val response = client.get("https://api.modrinth.com/v2/version/${version}")
        if (response.status == HttpStatusCode.NotFound) {
            return null
        }
        check(response.status == HttpStatusCode.OK) { "Invalid response: ${response.status}" }
        return response.body<VersionInfo>()
    }

    /**
     * Get all versions of a given project.
     *
     * @param project The id or slug of the project.
     * @param loaders The types of loaders to filter for.
     * @param gameVersions The game versions to filter for.
     * @param featured Allows to filter for featured or non-featured versions only.
     */
    suspend fun projectVersions(
        project: String,
        loaders: Set<String> = emptySet(),
        gameVersions: Set<String> = emptySet(),
        featured: Boolean? = null,
    ): List<VersionInfo>? {
        val response = client.get("https://api.modrinth.com/v2/project/${project}/version") {
            for (loader in loaders) {
                parameter("loaders", loader)
            }
            for (gameVersion in gameVersions) {
                parameter("game_versions", gameVersion)
            }
            parameter("featured", featured)
        }
        if (response.status == HttpStatusCode.NotFound) {
            return null
        }
        check(response.status == HttpStatusCode.OK) { "Invalid response: ${response.status}" }
        return response.body<List<VersionInfo>>()
    }

    /**
     * Download the given [download] to the given [path].
     *
     * @param download The build download that should be downloaded.
     * @param path The path at which the download should be downloaded.
     */
    suspend fun downloadVersionFile(download: VersionInfo.File, path: Path): Result<Path> = runCatching {
        val filePath = if (path.isDirectory()) {
            path.resolve(download.filename)
        } else {
            path
        }
        filePath.deleteIfExists()
        val file = filePath.toFile()

        // Download the file.
        val digest = MessageDigest.getInstance("SHA-512")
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
        download.hashes.sha512.let { expectedHash ->
            val hash = digest.digest()
            val actualHash = HexFormat.of().formatHex(hash)
            if (actualHash != expectedHash) {
                file.delete()
                throw IllegalStateException("Download has invalid hash: Expected $expectedHash, actual $actualHash")
            }
        }

        filePath
    }

    @JvmRecord
    /**
     * Information about a Modrinth project.
     *
     * @property id The id of the project, encoded as a base62 string.
     * @property slug The slug of the project, used for vanity URLs.
     * @property title The title of the project.
     * @property description A short description of the project.
     * @property categories A list of the categories that the project has.
     * @property clientSide The client side support of the project.
     * @property serverSide The server side support of the project.
     * @property projectType The project type of the project.
     * @property downloads The total number of downloads of the project.
     * @property iconUrl The URL of the projects icon.
     * @property color The RGB color of the project.
     * @property threadId The ID of the moderation thread associated with this project.
     * @property monetizationStatus
     * @property body A long form description of the project.
     * @property status The status of the project.
     * @property requestedStatus The requested status when submitting  for review or scheduling the project for release.
     * @property additionalCategories A list of categories which are searchable but non-primary.
     * @property issuesUrl Am optional link to where to submit bugs or issues with the project.
     * @property sourceUrl An optional link to the source code of the project.
     * @property wikiUrl An optional link to the projects wiki page or other relevant information.
     * @property discordUrl An optional invite link to the projects discord.
     * @property donationUrls A list of donation links for the project.
     * @property team The id of the team that has ownership of this project.
     * @property moderatorMessage A message that a moderator sent regarding the project.
     * @property published The date the project was published.
     * @property updated The date the project was last updated.
     * @property approved The date the projects status was set to an approved status.
     * @property queued The date the projects status was submitted to moderators for review.
     * @property followers The total number of users following the project.
     * @property license The license of the project.
     * @property versions A list of version ids of the project. (Will never be empty unless draft status)
     * @property gameVersions A list of all the game versions supported by the project.
     * @property loaders A list of all the loaders supported by the project.
     * @property gallery A list of images that have been uploaded to the projects gallery.
     */
    data class ProjectInfo(
        val id: String,
        val slug: String,
        val title: String,
        val description: String,
        val categories: List<String>,
        val clientSide: ProjectSupport,
        val serverSide: ProjectSupport,
        val projectType: ProjectType,
        val downloads: Int,
        val iconUrl: String,
        val color: Int,
        val threadId: String,
        val monetizationStatus: ProjectMonetizationStatus,
        val body: String,
        val status: ProjectStatus,
        val requestedStatus: ProjectStatus?,
        val additionalCategories: List<String>,
        val issuesUrl: String?,
        val sourceUrl: String?,
        val wikiUrl: String?,
        val discordUrl: String?,
        val donationUrls: List<DonationUrl>,
        val team: String,
        val moderatorMessage: ModeratorMessage?,
        val published: Instant,
        val updated: Instant,
        val approved: Instant?,
        val queued: Instant?,
        val followers: Int,
        val license: License,
        val versions: List<String>,
        val gameVersions: Set<String>,
        val loaders: Set<String>,
        val gallery: List<GalleryImage>,
    ) {

        /**
         * The license of a project
         * @property id The SPDX license id of the project.
         * @property name The long name of the license.
         * @property url The url to this license.
         */
        @JvmRecord
        data class License(
            val id: String,
            val name: String,
            val url: String?,
        )

        /**
         * An image in the projects' gallery.
         * @property url The URL of the gallery image.
         * @property featured Whether the image is featured in the gallery.
         * @property title The title of the gallery image.
         * @property description The description of the gallery image.
         * @property created The date and time the gallery image was created.
         * @property ordering The order of the gallery image. Gallery images are sorted by this field and then alphabetically by title.
         */
        @JvmRecord
        data class GalleryImage(
            val url: String,
            val featured: Boolean,
            val title: String?,
            val description: String?,
            val created: Instant,
            val ordering: Int,
        )

        /**
         * A donation link for the project.
         * @property id The id of the donation platform.
         * @property platform THe donation platform
         * @property url The URL of the donation platform and user.
         */
        @JvmRecord
        data class DonationUrl(
            val id: String,
            val platform: String,
            val url: String,
        )

        /**
         * A message that a moderator sent regarding the project
         * @property message The message that a moderator has left for the project.
         * @property body The longer body of the message that a moderator has left for the project.
         */
        @JvmRecord
        data class ModeratorMessage(
            val message: String,
            val body: String?,
        )
    }

    enum class ProjectSupport {
        REQUIRED,
        OPTIONAL,
        UNSUPPORTED,
        UNKNOWN,
    }

    enum class ProjectStatus {
        APPROVED,
        ARCHIVED,
        REJECTED,
        DRAFT,
        UNLISTED,
        PROCESSING,
        WITHHELD,
        SCHEDULED,
        PRIVATE,
        UNKNOWN,
    }

    enum class ProjectType {
        MOD,
        MODPACK,
        RESOURCEPACK,
        SHADER,
    }

    enum class ProjectMonetizationStatus {
        MONETIZED,
        DEMONETIZED,
        FORCE_DEMONETIZED,
    }

    /**
     * Information about a Modrinth project version.
     *
     * @property id The id of the version, encoded as a base62 string.
     * @property projectId The id of the project this version is for.
     * @property authorId The id of the author who published this version.
     * @property datePublished When this version was published.
     * @property downloads The number of times this version has been downloaded.
     * @property files A list of files available for download for this version.
     * @property name The name of this version.
     * @property versionNumber The version number of this version. Ideally will follow semantic versioning.
     * @property changelog The changelog for this version.
     * @property dependencies A list of specific versions of projects that this version depends on.
     * @property gameVersions A list of versions of Minecraft that this version supports.
     * @property versionType The release channel for this version.
     * @property loaders The mod loaders that this version supports.
     * @property featured Whether the version is featured or not.
     * @property status The status of the version.
     * @property requestedStatus The requested status of the version.
     */
    @JvmRecord
    data class VersionInfo(
        val id: String,
        val projectId: String,
        val authorId: String,
        val datePublished: Instant,
        val downloads: Int,
        val files: List<File>,
        val name: String,
        val versionNumber: String,
        val changelog: String?,
        val dependencies: List<Dependency>,
        val gameVersions: Set<String>,
        val versionType: VersionType,
        val loaders: Set<String>,
        val featured: Boolean,
        val status: VersionStatus,
        val requestedStatus: VersionStatus?,
    ) {

        /**
         * The primary file of the version.
         */
        val primaryFile: File
            get() = files.first(File::primary)

        /**
         * A dependency of a version
         * @property dependencyType The type of dependency that this version has.
         * @property projectId The id of the project that this version depends on.
         * @property versionId The id of the version that this version depends on.
         * @property fileName The file name of the dependency, mostly used for showing external dependencies on modpacks.
         */
        @JvmRecord
        data class Dependency(
            val dependencyType: VersionDependencyType,
            val projectId: String?,
            val versionId: String?,
            val fileName: String?,
        )

        /**
         * A file of a version.
         * @property url A direct link to the file.
         * @property filename The name of the file.
         * @property primary Whether this file is the primary one for its version.
         * Only a maximum of one file per version will have this set to true.
         * If there are not any primary files, it can be inferred that the first file is the primary one.
         * @property size The size of the file in bytes.
         * @property fileType The type of the file.
         * @property hashes A map of hashes of the file.
         */
        @JvmRecord
        data class File(
            val url: String,
            val filename: String,
            val primary: Boolean,
            val hashes: Hashes,
            val size: Long,
            val fileType: VersionFileType?,
        ) {

            /**
             * A hash of a version file.
             * @property sha512 The SHA512 hash of the file.
             * @property sha1 The SHA1 hash of the file.
             */
            @JvmRecord
            data class Hashes(
                val sha512: String,
                val sha1: String,
            )
        }
    }

    enum class VersionType {
        RELEASE,
        BETA,
        ALPHA,
        ;

        fun isAtLeast(versionType: VersionType): Boolean {
            return this <= versionType
        }
    }

    enum class VersionStatus {
        LISTED,
        ARCHIVED,
        DRAFT,
        UNLISTED,
        SCHEDULED,
        UNKNOWN,
    }

    enum class VersionDependencyType {
        REQUIRED,
        OPTIONAL,
        INCOMPATIBLE,
        EMBEDDED,
    }

    enum class VersionFileType {
        REQUIRED_RESOURCE_PACK,
        OPTIONAL_RESOURCE_PACK,
        SOURCES_JAR,
        DEV_JAR,
        JAVADOC_JAR,
        UNKNOWN,
        SIGNATURE,
    }

    private class EnumIdSerializer<T : Enum<T>>(
        val entries: Collection<T>,
    ) : JsonDeserializer<T> {

        override fun deserialize(json: JsonElement?, typeOfT: Type, context: JsonDeserializationContext): T? {
            if (json == null) {
                return null
            }
            val id = json.asJsonPrimitive.asString
            return entries.find { it.name.lowercase().replace('_', '-') == id }
        }

        companion object {
            inline fun <reified T : Enum<T>> create(): EnumIdSerializer<T> {
                return EnumIdSerializer(enumEntries<T>())
            }
        }
    }

    private inline fun <reified T : Enum<T>> GsonBuilder.registerEnumIdTypeAdapter() {
        registerTypeAdapter(T::class.java, EnumIdSerializer.create<T>())
    }
}
