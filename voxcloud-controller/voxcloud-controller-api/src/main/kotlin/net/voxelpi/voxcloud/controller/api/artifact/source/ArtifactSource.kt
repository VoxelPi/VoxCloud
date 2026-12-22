package net.voxelpi.voxcloud.controller.api.artifact.source

import com.google.gson.reflect.TypeToken
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.controller.api.artifact.ArtifactConfig
import net.voxelpi.voxcloud.controller.api.artifact.ArtifactDefinition
import net.voxelpi.voxcloud.controller.api.artifact.ArtifactFilter
import net.voxelpi.voxcloud.controller.api.artifact.ArtifactVersion
import net.voxelpi.voxcloud.controller.api.artifact.catalog.ArtifactCatalogSnapshot
import net.voxelpi.voxcloud.controller.api.artifact.catalog.ArtifactCatalogState
import net.voxelpi.voxcloud.controller.api.artifact.repository.ArtifactInstallation
import net.voxelpi.voxcloud.controller.api.artifact.repository.ArtifactInstallationMeta
import java.nio.file.Path
import kotlin.reflect.KType

public abstract class ArtifactSource<C : ArtifactConfig, D : ArtifactCatalogState, F : ArtifactFilter, M : ArtifactInstallationMeta<V>, V : ArtifactVersion>(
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
     *
     * @param config The configuration of the artifact.
     * @param previousState The previous state of the artifact, or null if none is available.
     * @return The fetched state if successful.
     */
    public abstract suspend fun fetchCatalogState(config: C, previousState: D?): Result<D>

    /**
     * Checks if the given [version] is available in the catalog of the artifact.
     *
     * @param config The configuration of the artifact.
     * @param catalog The current state of the catalog of the artifact.
     * @param version The version that should be checked.
     * @return Whether the version is available in the catalog.
     */
    public abstract fun isVersionInCatalog(config: C, catalog: D, version: V): Boolean

    /**
     * Returns a relative path to the directory for the given [version] of the artifact.
     * The path is relative to the base directory of the repository.
     *
     * @param id The id of the artifact.
     * @param config The configuration of the source.
     * @param catalog The catalog of the artifact.
     * @param version The version of which the artifact directory should be returned.
     */
    public abstract fun repositoryVersionDirectory(id: String, config: C, catalog: D, version: V): Path

    /**
     * Returns the name for the given installation file for the given [version] of the artifact.
     *
     * @param id The id of the artifact.
     * @param config The configuration of the source.
     * @param catalog The catalog of the artifact.
     * @param version The version of which the artifact name should be returned.
     */
    public abstract fun repositoryVersionInstallationFile(id: String, config: C, catalog: D, version: V): String

    /**
     * Installs an artifact version to the local artifact repository.
     *
     * @param config The configuration of the source.
     * @param catalog The catalog of the artifact.
     * @param version The version of the artifact that should be installed.
     * @return The [ArtifactInstallation] of the downloaded artifact.
     */
    public abstract suspend fun downloadVersion(
        config: C,
        catalog: D,
        version: V,
        destination: Path,
    ): Result<M>

    /**
     * Checks whether the given [filter] accepts the given [version]
     */
    public abstract fun doesFilterAcceptVersion(
        config: C,
        catalog: D,
        filter: F,
        version: V,
    ): Boolean

    /**
     * Selects the newest version from the given [installedVersions].
     */
    public abstract fun selectNewestInstalledVersion(
        config: C,
        catalog: D,
        installedVersions: Iterable<Pair<V, ArtifactInstallation<M>>>,
    ): V?

    /**
     * Returns the newest version available in the catalog of the artifact that passes the given [filter].
     *
     * @param config The configuration of the source.
     * @param catalog The catalog of the artifact.
     * @param filter The filter that the version has to pass.
     * @return The newest version that passes the filter, of `null` if no such version exists.
     */
    public abstract fun newestCatalogVersion(
        config: C,
        catalog: D,
        filter: F,
    ): V?

    /**
     * Selects the newer version.
     */
    public abstract fun selectNewerVersion(config: C, catalog: D, version1: V, version2: V): V

    /**
     * Selects the newer version or null if both are null.
     */
    public fun selectNewerVersionOrNull(config: C, catalog: D, version1: V?, version2: V?): V? {
        return when {
            version1 != null && version2 != null -> selectNewerVersion(config, catalog, version1, version2)
            version1 != null -> version1
            version2 != null -> version2
            else -> null
        }
    }

    public abstract fun supportedPlatforms(config: C, fileMeta: M): Set<InstancePlatform>

    /**
     * Additional jvm parameters that should be applied.
     */
    public abstract fun jvmParameters(config: C, catalog: D, version: V): List<String>
}
