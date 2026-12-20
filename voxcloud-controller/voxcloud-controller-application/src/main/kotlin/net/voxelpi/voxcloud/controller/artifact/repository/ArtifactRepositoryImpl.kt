package net.voxelpi.voxcloud.controller.artifact.repository

import com.google.gson.Gson
import com.google.gson.JsonObject
import net.voxelpi.mclib.api.util.gsonTypeTokenOf
import net.voxelpi.voxcloud.controller.api.artifact.ArtifactFilter
import net.voxelpi.voxcloud.controller.api.artifact.ArtifactVersion
import net.voxelpi.voxcloud.controller.api.artifact.catalog.ArtifactCatalogState
import net.voxelpi.voxcloud.controller.api.artifact.repository.ArtifactInstallation
import net.voxelpi.voxcloud.controller.api.artifact.repository.ArtifactInstallationMeta
import net.voxelpi.voxcloud.controller.api.artifact.repository.ArtifactRepository
import net.voxelpi.voxcloud.controller.api.artifact.source.ArtifactConfiguredSource
import net.voxelpi.voxcloud.controller.artifact.catalog.ArtifactCatalogImpl
import net.voxelpi.voxcloud.controller.util.sha256
import java.nio.file.Path
import java.time.Instant
import kotlin.io.path.ExperimentalPathApi
import kotlin.io.path.bufferedReader
import kotlin.io.path.createParentDirectories
import kotlin.io.path.deleteRecursively
import kotlin.io.path.div
import kotlin.io.path.notExists
import kotlin.io.path.relativeTo
import kotlin.io.path.writeText

class ArtifactRepositoryImpl<D : ArtifactCatalogState, F : ArtifactFilter, M : ArtifactInstallationMeta<V>, out S : ArtifactConfiguredSource<*, D, F, M, *, V>, V : ArtifactVersion> private constructor(
    val source: S,
    val catalog: ArtifactCatalogImpl<D, F, M, S, V>,
    val dataDirectory: Path,
    private val gson: Gson,
) : ArtifactRepository<F, M, V> {

    val repositoryDirectory = dataDirectory / "repository"
    val indexFile = dataDirectory / "repository.json"
    val repositoryTagsFile = dataDirectory / "tags.json"

    override val versions: Map<V, ArtifactInstallation<M>>
        field = mutableMapOf<V, ArtifactInstallation<M>>()

    fun installationDirectory(version: V): Path {
        return repositoryDirectory / source.repositoryVersionDirectory(catalog.state, version)
    }

    fun installationFile(version: V): Path {
        return installationDirectory(version) / source.repositoryVersionInstallationFile(catalog.state, version)
    }

    // Loads the repositories index from disk.
    fun loadIndex() = runCatching {
        versions.clear()

        // Get the repository file.
        if (indexFile.notExists()) {
            // Create empty index if no repository exists.
            indexFile.createParentDirectories()
            indexFile.writeText("{}\n")
            return@runCatching
        }

        // Parse index.
        val index = try {
            gson.fromJson(indexFile.bufferedReader(Charsets.UTF_8), gsonTypeTokenOf<Map<String, ArtifactRepositoryIndexEntry>>())
        } catch (exception: Exception) {
            throw IllegalStateException("Failed to parse artifact repository index.", exception)
        }

        // Generate versions map.
        val artifactInstallations = index.mapValues { (key, value) ->
            ArtifactInstallation<M>(
                value.path,
                value.installedAt,
                value.sha256,
                gson.fromJson(value.meta, source.fileMetaTypeToken),
            )
        }
        versions.putAll(artifactInstallations.mapKeys { it.value.meta.artifactFileVersion() })
    }

    /**
     * Saves the current state of the repository index to disk.
     */
    fun saveIndex() {
        val data = versions.mapKeys { it.key.toString() }
        indexFile.createParentDirectories()
        indexFile.writeText(gson.toJson(data))
    }

    override suspend fun install(version: V): Result<ArtifactInstallation<M>> = runCatching {
        // Get the installation directory for the given artifact.
        val installationFile = installationFile(version)
        installationFile.createParentDirectories()

        // Download the artifact version.
        val installationMeta = source.downloadVersion(catalog.state, version, installationFile).getOrElse {
            throw IllegalStateException("Failed to install version $version", it)
        }
        val installation = ArtifactInstallation(
            installationFile.relativeTo(repositoryDirectory),
            Instant.now(),
            installationFile.sha256(),
            installationMeta,
        )

        // TODO: Run post hooks.

        // Update the repository index.
        versions[version] = installation
        saveIndex()

        installation
    }

    @OptIn(ExperimentalPathApi::class)
    override suspend fun uninstall(version: V): Result<ArtifactInstallation<M>?> = runCatching {
        // Remove the version from the index.
        val installation = versions.remove(version)
            ?: return@runCatching null
        saveIndex()

        // Delete the file.
        installation.path.deleteRecursively()

        return@runCatching installation
    }

    override fun newestVersion(filter: F): V? {
        val filteredVersions = versions.filterKeys { source.doesFilterAcceptVersion(catalog.state, filter, it) }
        return source.selectNewestInstalledVersion(catalog.state, filteredVersions.entries.map { it.key to it.value })
    }

    private data class ArtifactRepositoryIndexEntry(
        val path: Path,
        val installedAt: Instant,
        val sha256: String,
        val meta: JsonObject,
    )

    companion {
        fun <D : ArtifactCatalogState, F : ArtifactFilter, M : ArtifactInstallationMeta<V>, S : ArtifactConfiguredSource<*, D, F, M, *, V>, V : ArtifactVersion> load(
            source: S,
            catalog: ArtifactCatalogImpl<D, F, M, S, V>,
            dataDirectory: Path,
            gson: Gson,
        ): Result<ArtifactRepositoryImpl<D, F, M, S, V>> = runCatching {
            val repository = ArtifactRepositoryImpl(source, catalog, dataDirectory, gson)

            // Load repository.
            repository.loadIndex().onFailure {
                throw IllegalStateException("Failed to load repository index.", it)
            }

            return@runCatching repository
        }
    }
}
