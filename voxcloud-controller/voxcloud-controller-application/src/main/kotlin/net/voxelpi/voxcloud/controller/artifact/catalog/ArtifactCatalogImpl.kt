package net.voxelpi.voxcloud.controller.artifact.catalog

import com.google.gson.Gson
import io.github.oshai.kotlinlogging.KotlinLogging
import net.voxelpi.voxcloud.controller.api.artifact.ArtifactFilter
import net.voxelpi.voxcloud.controller.api.artifact.ArtifactVersion
import net.voxelpi.voxcloud.controller.api.artifact.catalog.ArtifactCatalog
import net.voxelpi.voxcloud.controller.api.artifact.catalog.ArtifactCatalogSnapshot
import net.voxelpi.voxcloud.controller.api.artifact.catalog.ArtifactCatalogState
import net.voxelpi.voxcloud.controller.api.artifact.repository.ArtifactInstallationMeta
import net.voxelpi.voxcloud.controller.api.artifact.source.ArtifactConfiguredSource
import java.nio.file.Path
import java.time.Instant
import kotlin.io.path.bufferedReader
import kotlin.io.path.createParentDirectories
import kotlin.io.path.div
import kotlin.io.path.exists
import kotlin.io.path.writeText

class ArtifactCatalogImpl<D : ArtifactCatalogState, F : ArtifactFilter, M : ArtifactInstallationMeta<V>, out S : ArtifactConfiguredSource<*, D, F, M, *, V>, V : ArtifactVersion> private constructor(
    val source: S,
    val dataDirectory: Path,
    state: D,
    fetched: Instant,
    private val gson: Gson,
) : ArtifactCatalog<D, F, V> {

    override var state: D = state
        private set

    override var fetched: Instant = fetched
        private set

    val catalogFile = dataDirectory / "catalog.json"

    override fun contains(version: V): Boolean {
        return source.isVersionInCatalog(state, version)
    }

    override suspend fun fetch(): Result<D> = runCatching {
        // Fetch catalog.
        this.state = source.fetchCatalogState(this.state).getOrThrow()
        this.fetched = Instant.now()
        save().onFailure {
            logger.warn(it) { "Failed to store catalog of artifact '${source.id}'" }
        }

        return@runCatching this.state
    }

    /**
     * Writes the current catalog snapshot to disk.
     */
    fun save(): Result<Unit> = synchronized(catalogFile) {
        runCatching {
            // Store fetched catalog.
            val catalogFile = dataDirectory / "catalog.json"
            catalogFile.createParentDirectories()
            catalogFile.writeText(gson.toJson(ArtifactCatalogSnapshot(fetched, state)))
        }
    }

    override fun newestVersion(filter: F): V? {
        return source.newestCatalogVersion(state, filter)
    }

    companion {
        private val logger = KotlinLogging.logger {}

        /**
         * Loads an artifact catalog from a given directory.
         * If no catalog has been
         */
        suspend fun <D : ArtifactCatalogState, F : ArtifactFilter, M : ArtifactInstallationMeta<V>, S : ArtifactConfiguredSource<*, D, F, M, *, V>, V : ArtifactVersion> load(
            source: S,
            dataDirectory: Path,
            gson: Gson,
        ): Result<ArtifactCatalogImpl<D, F, M, S, V>> = runCatching {
            // Load the artifact data snapshot.
            val catalogFile = dataDirectory / "catalog.json"

            // Parse previously fetched catalog if it exists.
            if (catalogFile.exists()) {
                (val fetched, val state) = gson.fromJson(catalogFile.bufferedReader(), source.catalogSnapshotTypeToken)
                return@runCatching ArtifactCatalogImpl(source, dataDirectory, state, fetched, gson)
            }

            // Otherwise fetch the latest state from the source.
            val state = source.fetchCatalogState(null).getOrThrow()
            val catalog = ArtifactCatalogImpl(source, dataDirectory, state, Instant.now(), gson)
            catalog.save().onFailure {
                logger.warn(it) { "Failed to store initial catalog of artifact '${source.id}'" }
            }
            return@runCatching catalog
        }
    }
}
