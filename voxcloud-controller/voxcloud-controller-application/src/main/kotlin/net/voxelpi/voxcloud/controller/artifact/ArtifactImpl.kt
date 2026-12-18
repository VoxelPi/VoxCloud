package net.voxelpi.voxcloud.controller.artifact

import com.google.gson.FieldNamingPolicy
import com.google.gson.GsonBuilder
import com.google.gson.JsonObject
import net.voxelpi.mclib.api.util.gsonTypeTokenOf
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.cloud.api.serialization.gson.InstancePlatformSerializer
import net.voxelpi.voxcloud.cloud.api.serialization.gson.InstantSerializer
import net.voxelpi.voxcloud.cloud.api.serialization.gson.PathSerializer
import net.voxelpi.voxcloud.cloud.api.util.Change
import net.voxelpi.voxcloud.controller.api.artifact.Artifact
import net.voxelpi.voxcloud.controller.api.artifact.ArtifactTag
import net.voxelpi.voxcloud.controller.api.artifact.source.ArtifactConfig
import net.voxelpi.voxcloud.controller.api.artifact.source.ArtifactCatalog
import net.voxelpi.voxcloud.controller.api.artifact.source.ArtifactCatalogSnapshot
import net.voxelpi.voxcloud.controller.api.artifact.source.ArtifactFileData
import net.voxelpi.voxcloud.controller.api.artifact.source.ArtifactFileMeta
import net.voxelpi.voxcloud.controller.api.artifact.source.ArtifactFilter
import net.voxelpi.voxcloud.controller.api.artifact.source.ArtifactSource
import net.voxelpi.voxcloud.controller.api.artifact.source.ArtifactVersion
import java.nio.file.Path
import java.time.Instant
import kotlin.io.path.bufferedReader
import kotlin.io.path.createParentDirectories
import kotlin.io.path.div
import kotlin.io.path.notExists
import kotlin.io.path.writeText

class ArtifactImpl<C : ArtifactConfig, D : ArtifactCatalog, F : ArtifactFilter, M : ArtifactFileMeta<V>, out S : ArtifactSource<C, D, F, M, V>, V : ArtifactVersion>(
    override val id: String,
    override val source: S,
    override val config: C,
    override var catalog: ArtifactCatalogSnapshot<D>,
    val dataDirectory: Path,
    val repositoryDirectory: Path,
) : Artifact<C, D, F, M, S, V> {

    override val versions: MutableMap<V, ArtifactFileData<M>> = mutableMapOf()
    override val tags: MutableMap<String, ArtifactTag<F, V>> = mutableMapOf()

    private val gson = GsonBuilder().apply {
        registerTypeAdapter(InstancePlatform::class.java, InstancePlatformSerializer)
        registerTypeAdapter(Instant::class.java, InstantSerializer)
        registerTypeHierarchyAdapter(Path::class.java, PathSerializer)
        setPrettyPrinting()
        setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES)
    }.create()

    fun loadRepository(): Result<Unit> = runCatching {
        versions.clear()

        // Get the repository file.
        val repositoryFile = repositoryFile
        if (repositoryFile.notExists()) {
            repositoryFile.createParentDirectories()
            repositoryFile.writeText("{}\n")
            return@runCatching
        }

        val artifactFilesDefinitions = gson.fromJson(repositoryFile.bufferedReader(Charsets.UTF_8), gsonTypeTokenOf<Map<String, ArtifactFileDataDefinition>>())
        val artifactFiles = artifactFilesDefinitions.mapValues { (key, value) ->
            ArtifactFileData<M>(
                value.path,
                value.installedAt,
                value.sha256,
                gson.fromJson<M>(value.meta, source.fileMetaTypeToken),
            )
        }
        versions.putAll(artifactFiles.mapKeys { it.value.meta.artifactFileVersion() })
    }

    fun saveRepository(): Result<Unit> = runCatching {
        val data = versions.mapKeys { it.key.toString() }
        repositoryFile.createParentDirectories()
        repositoryFile.writeText(gson.toJson(data))
    }

    fun loadTags(): Result<Unit> = runCatching {
        tags.clear()

        val tagsFile = tagsFile
        if (tagsFile.notExists()) {
            tagsFile.createParentDirectories()
            tagsFile.writeText("{}\n")
            return@runCatching
        }

        val tagDefinitions = gson.fromJson(tagsFile.bufferedReader(Charsets.UTF_8), gsonTypeTokenOf<Map<String, ArtifactTagDefinition>>())
        val tags = tagDefinitions.mapValues { (key, value) ->
            ArtifactTag<F, V>(
                gson.fromJson(value.filter, source.filterTypeToken),
                gson.fromJson(value.version, source.versionTypeToken),
            )
        }

        this.tags.putAll(tags)
    }

    fun saveTags(): Result<Unit> = runCatching {
        tagsFile.createParentDirectories()
        tagsFile.writeText(gson.toJson(tags))
    }

    override suspend fun fetch(): Result<ArtifactCatalogSnapshot<D>> {
        // Fetch catalog.
        val snapshot = source.fetchArtifactCatalogSnapshot(config, catalog, dataDirectory).getOrElse {
            return Result.failure(it)
        }

        // Store fetched catalog.
        val catalogFile = dataDirectory / "catalog.json"
        catalogFile.writeText(gson.toJson(snapshot))

        // Return fetched catalog.
        this.catalog = snapshot
        return Result.success(snapshot)
    }

    override suspend fun install(version: V): Result<ArtifactFileData<M>> = runCatching {
        val fileData = source.installVersion(config, catalog.state, version, repositoryDirectory).getOrThrow()

        // Store file data in repository.
        versions[version] = fileData
        saveRepository().getOrThrow()

        fileData
    }

    override suspend fun createTag(tagId: String, filter: F, version: V): Result<V> = runCatching {
        require(source.isVersionAccepted(config, catalog.state, filter, version)) { "Version is not valid for the given filter" }

        // Install artifact if necessary.
        if (!isVersionInstalled(version)) {
            require(isVersionAvailable(version)) { "Version $version doesn't exist for artifact $id" }
            val _ = install(version).getOrElse {
                throw IllegalStateException("Failed to install artifact version $version", it)
            }
        }

        // Create and register tag.
        val tag = ArtifactTag(filter, version)
        tags[tagId] = tag
        saveTags().getOrThrow()
        return@runCatching version
    }

    override suspend fun createTag(tagId: String, filter: F): Result<V> = runCatching {
        val latestInstalledVersion = source.latestInstalledVersion(config, catalog.state, versions, filter)
        val latestAvailableVersion = source.latestAvailableVersion(config, catalog.state, filter)
        val version = source.laterVersionOrNull(config, catalog.state, latestInstalledVersion, latestAvailableVersion)
            ?: throw IllegalStateException("No version available for the given filter")

        createTag(tagId, filter, version).getOrThrow()
    }

    override suspend fun updateTag(tagId: String): Result<Change<V>> = runCatching {
        val tag = tags[tagId]
            ?: throw IllegalArgumentException("No tag with the id '$tagId' exists")

        val latestInstalledVersion = source.latestInstalledVersion(config, catalog.state, versions, tag.filter)
        val latestAvailableVersion = source.latestAvailableVersion(config, catalog.state, tag.filter)
        val version = source.laterVersionOrNull(config, catalog.state, latestInstalledVersion, latestAvailableVersion)
            ?: throw IllegalStateException("No version available for the given filter")

        val previousVersion = tag.version
        val _ = createTag(tagId, tag.filter, version).getOrThrow()

        Change(from = previousVersion, to = version)
    }

    override fun deleteTag(tagId: String): Result<ArtifactTag<F, V>?> = runCatching {
        val state = tags.remove(tagId)
        saveTags().getOrThrow()
        state
    }

    override fun latestVersion(filter: F): V? {
        val latestInstalledVersion = source.latestInstalledVersion(config, catalog.state, versions, filter)
        val latestAvailableVersion = source.latestAvailableVersion(config, catalog.state, filter)
        return source.laterVersionOrNull(config, catalog.state, latestInstalledVersion, latestAvailableVersion)
    }

    private val repositoryFile: Path
        get() = dataDirectory / "repository.json"

    private val tagsFile: Path
        get() = dataDirectory / "tags.json"

    private data class ArtifactFileDataDefinition(
        val path: Path,
        val installedAt: Instant,
        val sha256: String,
        val meta: JsonObject,
    )

    private data class ArtifactTagDefinition(
        val filter: JsonObject,
        val version: JsonObject,
    )
}
