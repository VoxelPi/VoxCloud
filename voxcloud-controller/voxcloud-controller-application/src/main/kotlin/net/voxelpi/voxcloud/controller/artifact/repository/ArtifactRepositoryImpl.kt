package net.voxelpi.voxcloud.controller.artifact.repository

import com.google.gson.Gson
import com.google.gson.JsonObject
import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.runInterruptible
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import net.voxelpi.mclib.api.util.gsonTypeTokenOf
import net.voxelpi.voxcloud.controller.api.artifact.ArtifactFilter
import net.voxelpi.voxcloud.controller.api.artifact.ArtifactVersion
import net.voxelpi.voxcloud.controller.api.artifact.InstallationStep
import net.voxelpi.voxcloud.controller.api.artifact.catalog.ArtifactCatalogState
import net.voxelpi.voxcloud.controller.api.artifact.repository.ArtifactInstallation
import net.voxelpi.voxcloud.controller.api.artifact.repository.ArtifactInstallationMeta
import net.voxelpi.voxcloud.controller.api.artifact.repository.ArtifactRepository
import net.voxelpi.voxcloud.controller.api.artifact.source.ArtifactConfiguredSource
import net.voxelpi.voxcloud.controller.artifact.catalog.ArtifactCatalogImpl
import net.voxelpi.voxcloud.controller.util.sha256
import java.nio.file.Path
import java.time.Instant
import java.util.concurrent.TimeUnit
import kotlin.io.path.absolutePathString
import kotlin.io.path.bufferedReader
import kotlin.io.path.createParentDirectories
import kotlin.io.path.deleteIfExists
import kotlin.io.path.div
import kotlin.io.path.notExists
import kotlin.io.path.relativeTo
import kotlin.io.path.writeText

class ArtifactRepositoryImpl<D : ArtifactCatalogState, F : ArtifactFilter, M : ArtifactInstallationMeta<V>, out S : ArtifactConfiguredSource<*, D, F, M, *, V>, V : ArtifactVersion> private constructor(
    val source: S,
    val catalog: ArtifactCatalogImpl<D, F, M, S, V>,
    val dataDirectory: Path,
    private val installationSteps: List<InstallationStep>,
    private val gson: Gson,
) : ArtifactRepository<F, M, V> {

    val repositoryDirectory = dataDirectory / "repository"
    val indexFile = dataDirectory / "repository.json"
    private val mutationMutex = Mutex()

    @Volatile
    override var content: Map<V, ArtifactInstallation<M>> = emptyMap()
        private set

    override val versions: Set<V>
        get() = content.keys

    override fun contains(version: V): Boolean {
        return version in content
    }

    override fun get(version: V): ArtifactInstallation<M>? {
        return content[version]
    }

    fun installationDirectory(version: V): Path {
        return repositoryDirectory / source.repositoryVersionDirectory(catalog.state, version)
    }

    fun installationFile(version: V): Path {
        return installationDirectory(version) / source.repositoryVersionInstallationFile(catalog.state, version)
    }

    // Loads the repositories index from disk.
    suspend fun load() = mutationMutex.withLock {
        runCatching {
            // Get the repository file.
            if (indexFile.notExists()) {
                // Create empty index if no repository exists.
                indexFile.createParentDirectories()
                indexFile.writeText("{}\n")
                this.content = emptyMap()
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

            this.content = artifactInstallations.mapKeys { it.value.meta.artifactFileVersion() }
        }
    }

    /**
     * Saves the current state of the repository index to disk.
     */
    private fun save(content: Map<V, ArtifactInstallation<M>>): Result<Unit> = runCatching {
        val data = content.mapKeys { it.key.toString() }
        indexFile.createParentDirectories()
        indexFile.writeText(gson.toJson(data))
    }

    override suspend fun install(version: V): Result<ArtifactInstallation<M>> = runCatching {
        // Get the installation directory for the given artifact.
        val installationDirectory = installationDirectory(version)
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

        for (step in installationSteps) {
            when (step) {
                is InstallationStep.Process -> {
                    val actualCommand = step.command.map {
                        it
                            .replace("{artifact_id}", source.id)
                            .replace("{artifact_file}", installationFile.absolutePathString())
                            .replace("{artifact_directory}", installationDirectory.absolutePathString())
                    }
                    logger.info { "Running installation step: ${actualCommand.joinToString(" ")}" }

                    val exitCode = withContext(Dispatchers.IO) {
                        val process = ProcessBuilder(actualCommand).apply {
                            directory(installationDirectory.toFile())
                            environment().putAll(step.environment)
                        }.start()

                        try {
                            process.outputStream.close()
                            launch {
                                process.inputStream.bufferedReader().forEachLine { line -> logger.info { line } }
                            }
                            launch {
                                process.errorStream.bufferedReader().forEachLine { line -> logger.error { line } }
                            }
                            check(runInterruptible { process.waitFor(5, TimeUnit.MINUTES) }) {
                                "Installation process for $version timed out after 5 minutes."
                            }
                            process.exitValue()
                        } finally {
                            if (process.isAlive) {
                                process.destroyForcibly().waitFor()
                            }
                        }
                    }
                    check(exitCode == 0) {
                        "Installation process for $version failed with exit code $exitCode."
                    }
                }
            }
        }

        mutationMutex.withLock {
            // Update the repository index.
            val updatedIndex = content + (version to installation)
            save(updatedIndex).onFailure {
                throw IllegalStateException("Failed to add version to repository index", it)
            }

            content = updatedIndex
            installation
        }
    }

    override suspend fun uninstall(version: V): Result<ArtifactInstallation<M>?> = mutationMutex.withLock {
        runCatching {
            // Remove the version from the index.
            val installation = content[version]
                ?: return@runCatching null

            // Update the repository index.
            val updatedIndex = content - version
            save(updatedIndex).onFailure {
                throw IllegalStateException("Failed to remove version from repository index", it)
            }
            content = updatedIndex

            // Delete the file.
            (repositoryDirectory / installation.path).deleteIfExists()

            return@runCatching installation
        }
    }

    override fun newestVersion(filter: F): V? {
        val catalogState = catalog.state
        val content = content

        val filteredVersions = content.filterKeys { source.doesFilterAcceptVersion(catalogState, filter, it) }
        return source.selectNewestInstalledVersion(catalogState, filteredVersions.entries.map { it.key to it.value })
    }

    private data class ArtifactRepositoryIndexEntry(
        val path: Path,
        val installedAt: Instant,
        val sha256: String,
        val meta: JsonObject,
    )

    companion {
        private val logger = KotlinLogging.logger {}

        fun <D : ArtifactCatalogState, F : ArtifactFilter, M : ArtifactInstallationMeta<V>, S : ArtifactConfiguredSource<*, D, F, M, *, V>, V : ArtifactVersion> load(
            source: S,
            catalog: ArtifactCatalogImpl<D, F, M, S, V>,
            dataDirectory: Path,
            installationSteps: List<InstallationStep>,
            gson: Gson,
        ): Result<ArtifactRepositoryImpl<D, F, M, S, V>> = runCatching {
            val repository = ArtifactRepositoryImpl(source, catalog, dataDirectory, installationSteps, gson)

            // Load repository.
            // Will never block, since the mutex is guaranteed to be unlocked.
            runBlocking {
                repository.load().onFailure {
                    throw IllegalStateException("Failed to load repository index.", it)
                }
            }

            return@runCatching repository
        }
    }
}
