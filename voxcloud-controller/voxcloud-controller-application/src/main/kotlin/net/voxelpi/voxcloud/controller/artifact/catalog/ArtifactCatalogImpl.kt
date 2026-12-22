package net.voxelpi.voxcloud.controller.artifact.catalog

import com.google.gson.Gson
import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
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
    snapshot: ArtifactCatalogSnapshot<D>,
    private val gson: Gson,
) : ArtifactCatalog<D, F, V> {

    private val mutationMutex = Mutex()

    @Volatile
    override var snapshot: ArtifactCatalogSnapshot<D> = snapshot
        private set

    val catalogFile = dataDirectory / "catalog.json"

    override fun contains(version: V): Boolean {
        return source.isVersionInCatalog(state, version)
    }

    override suspend fun fetch(): Result<D> = mutationMutex.withLock {
        runCatching {
            // Fetch catalog.
            val snapshot = ArtifactCatalogSnapshot(Instant.now(), source.fetchCatalogState(this.state).getOrThrow())
            save(snapshot).onFailure {
                throw IllegalStateException("Failed to update catalog file", it)
            }
            this.snapshot = snapshot

            return@runCatching this.state
        }
    }

    /**
     * Writes the current catalog snapshot to disk.
     */
    private fun save(newSnapshot: ArtifactCatalogSnapshot<D>): Result<Unit> = runCatching {
        // Store fetched catalog.
        catalogFile.createParentDirectories()
        catalogFile.writeText(gson.toJson(newSnapshot))
    }

    override fun newestVersion(filter: F): V? {
        return source.newestCatalogVersion(state, filter)
    }

    override fun jvmFlags(version: V): List<String> {
        return source.jvmParameters(state, version)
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
                val snapshot = gson.fromJson(catalogFile.bufferedReader(), source.catalogSnapshotTypeToken)
                return@runCatching ArtifactCatalogImpl(source, dataDirectory, snapshot, gson)
            }

            // Otherwise fetch the latest state from the source.
            val snapshot = ArtifactCatalogSnapshot(Instant.now(), source.fetchCatalogState(null).getOrThrow())
            val catalog = ArtifactCatalogImpl(source, dataDirectory, snapshot, gson)
            catalog.save(snapshot).onFailure {
                throw IllegalStateException("Failed to store initial catalog", it)
            }
            return@runCatching catalog
        }
    }
}
