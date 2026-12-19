package net.voxelpi.voxcloud.controller.api.artifact.source

import com.google.gson.reflect.TypeToken
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.controller.api.artifact.ArtifactDefinition
import java.nio.file.Path
import java.time.Instant
import kotlin.reflect.KType

public abstract class ArtifactSource<C : ArtifactConfig, D : ArtifactCatalog, F : ArtifactFilter, M : ArtifactFileMeta<V>, V : ArtifactVersion>(
    public val id: String,
    public val artifactType: KType,
) {

    public abstract val definitionTypeToken: TypeToken<ArtifactDefinition<C>>

    public abstract val catalogSnapshotTypeToken: TypeToken<ArtifactCatalogSnapshot<D>>

    public abstract val filterTypeToken: TypeToken<F>

    public abstract val fileMetaTypeToken: TypeToken<M>

    public abstract val versionTypeToken: TypeToken<V>

    /**
     * Fetches the latest state of the artifact catalog from the source.
     */
    protected abstract suspend fun fetchArtifactCatalog(
        config: C,
        previousCatalog: ArtifactCatalogSnapshot<D>?,
        artifactDirectory: Path,
    ): Result<D>

    /**
     * Fetches the latest snapshot of the artifact catalog from the source.
     */
    public suspend fun fetchArtifactCatalogSnapshot(
        config: C,
        previousCatalog: ArtifactCatalogSnapshot<D>?,
        artifactDirectory: Path,
    ): Result<ArtifactCatalogSnapshot<D>> {
        val data = fetchArtifactCatalog(config, previousCatalog, artifactDirectory).getOrElse { return Result.failure(it) }
        return Result.success(ArtifactCatalogSnapshot(Instant.now(), data))
    }

    /**
     * Installs an artifact version to the local artifact repository.
     */
    public abstract suspend fun installVersion(
        config: C,
        catalog: D,
        version: V,
        repositoryDirectory: Path,
    ): Result<ArtifactFileData<M>>

    public abstract fun supportedPlatforms(config: C, fileMeta: M): Set<InstancePlatform>

    public abstract fun isVersionAvailable(config: C, catalog: D, version: V): Boolean

    public abstract fun isVersionAccepted(config: C, catalog: D, filter: F, version: V): Boolean

    public abstract fun laterVersion(config: C, catalog: D, version1: V, version2: V): V

    public fun laterVersionOrNull(config: C, catalog: D, version1: V?, version2: V?): V? {
        return when {
            version1 != null && version2 != null -> laterVersion(config, catalog, version1, version2)
            version1 != null -> version1
            version2 != null -> version2
            else -> null
        }
    }

    public abstract fun latestInstalledVersion(config: C, catalog: D, versions: Map<V, ArtifactFileData<M>>, filter: F): V?

    public abstract fun latestAvailableVersion(config: C, catalog: D, filter: F): V?
}
