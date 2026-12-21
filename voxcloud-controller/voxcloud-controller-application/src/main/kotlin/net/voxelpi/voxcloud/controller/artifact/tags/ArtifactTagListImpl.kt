package net.voxelpi.voxcloud.controller.artifact.tags

import com.google.gson.Gson
import com.google.gson.JsonObject
import net.voxelpi.mclib.api.util.gsonTypeTokenOf
import net.voxelpi.voxcloud.cloud.api.util.Change
import net.voxelpi.voxcloud.controller.api.artifact.ArtifactFilter
import net.voxelpi.voxcloud.controller.api.artifact.ArtifactTag
import net.voxelpi.voxcloud.controller.api.artifact.ArtifactVersion
import net.voxelpi.voxcloud.controller.api.artifact.catalog.ArtifactCatalogState
import net.voxelpi.voxcloud.controller.api.artifact.repository.ArtifactInstallationMeta
import net.voxelpi.voxcloud.controller.api.artifact.source.ArtifactConfiguredSource
import net.voxelpi.voxcloud.controller.api.artifact.tags.ArtifactTagList
import net.voxelpi.voxcloud.controller.artifact.catalog.ArtifactCatalogImpl
import net.voxelpi.voxcloud.controller.artifact.repository.ArtifactRepositoryImpl
import java.nio.file.Path
import kotlin.io.path.bufferedReader
import kotlin.io.path.createParentDirectories
import kotlin.io.path.div
import kotlin.io.path.notExists
import kotlin.io.path.writeText

class ArtifactTagListImpl<D : ArtifactCatalogState, F : ArtifactFilter, M : ArtifactInstallationMeta<V>, out S : ArtifactConfiguredSource<*, D, F, M, *, V>, V : ArtifactVersion> private constructor(
    val source: S,
    val catalog: ArtifactCatalogImpl<D, F, M, S, V>,
    val repository: ArtifactRepositoryImpl<D, F, M, S, V>,
    val dataDirectory: Path,
    private val gson: Gson,
) : ArtifactTagList<F, V> {

    override val tags: Map<String, ArtifactTag<F, V>>
        field = mutableMapOf()

    val tagsFile = dataDirectory / "tags.json"

    fun load(): Result<Map<String, ArtifactTag<F, V>>> = runCatching {
        tags.clear()

        // Check if the tag file exists.
        if (tagsFile.notExists()) {
            // Create empty tags file.
            tagsFile.createParentDirectories()
            tagsFile.writeText("{}\n")
            return@runCatching emptyMap()
        }

        // Parse tag list file.
        val tags = try {
            val definitions = gson.fromJson(tagsFile.bufferedReader(Charsets.UTF_8), gsonTypeTokenOf<Map<String, ArtifactTagDefinition>>())
            definitions.mapValues { (key, value) ->
                ArtifactTag<F, V>(
                    gson.fromJson(value.filter, source.filterTypeToken),
                    gson.fromJson(value.version, source.versionTypeToken),
                )
            }
        } catch (exception: Exception) {
            throw IllegalStateException("Failed to parse tag list.", exception)
        }

        // Register all loaded tags.
        this.tags.putAll(tags)

        // Return loaded tags.
        tags
    }

    fun save(): Result<Unit> = runCatching {
        tagsFile.createParentDirectories()
        tagsFile.writeText(gson.toJson(tags))
    }

    override suspend fun create(tagId: String, filter: F): Result<V> = runCatching {
        val latestInstalledVersion = repository.newestVersion(filter)
        val latestAvailableVersion = catalog.newestVersion(filter)
        val version = source.selectNewerVersionOrNull(catalog.state, latestInstalledVersion, latestAvailableVersion)
            ?: throw IllegalStateException("No version available for the given filter")

        create(tagId, filter, version).getOrThrow()
    }

    override suspend fun create(tagId: String, filter: F, version: V): Result<V> = runCatching {
        require(source.doesFilterAcceptVersion(catalog.state, filter, version)) { "Version is not valid for the given filter" }

        // Install artifact if necessary.
        if (version !in repository) {
            require(version in catalog) { "Version $version doesn't exist for artifact ${source.id}" }
            val _ = repository.install(version).getOrElse {
                throw IllegalStateException("Failed to install artifact version $version", it)
            }
        }

        // Create and register tag.
        val tag = ArtifactTag(filter, version)
        tags[tagId] = tag
        save().getOrElse {
            throw IllegalStateException("Failed to save tags file", it)
        }
        return@runCatching version
    }

    override suspend fun update(tagId: String): Result<Change<V>> = runCatching {
        val tag = tags[tagId]
            ?: throw IllegalArgumentException("No tag with the id '$tagId' exists")

        val latestInstalledVersion = repository.newestVersion(tag.filter)
        val latestAvailableVersion = catalog.newestVersion(tag.filter)
        val version = source.selectNewerVersionOrNull(catalog.state, latestInstalledVersion, latestAvailableVersion)
            ?: throw IllegalStateException("No version available for the given filter")

        val previousVersion = tag.version
        val _ = create(tagId, tag.filter, version).getOrThrow()

        Change(from = previousVersion, to = version)
    }

    override fun delete(tagId: String): Result<ArtifactTag<F, V>?> = runCatching {
        val state = tags.remove(tagId)
        save().getOrThrow()
        return@runCatching state
    }

    private data class ArtifactTagDefinition(
        val filter: JsonObject,
        val version: JsonObject,
    )

    companion {
        fun <D : ArtifactCatalogState, F : ArtifactFilter, M : ArtifactInstallationMeta<V>, S : ArtifactConfiguredSource<*, D, F, M, *, V>, V : ArtifactVersion> load(
            source: S,
            catalog: ArtifactCatalogImpl<D, F, M, S, V>,
            repository: ArtifactRepositoryImpl<D, F, M, S, V>,
            dataDirectory: Path,
            gson: Gson,
        ): Result<ArtifactTagListImpl<D, F, M, S, V>> = runCatching {
            val tags = ArtifactTagListImpl(source, catalog, repository, dataDirectory, gson)

            // Load tags file.
            tags.load().onFailure {
                throw IllegalStateException("Failed to load tags file", it)
            }

            return@runCatching tags
        }
    }
}
