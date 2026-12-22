package net.voxelpi.voxcloud.controller.api.artifact.source

import com.google.gson.reflect.TypeToken
import net.voxelpi.voxcloud.controller.api.artifact.ArtifactConfig
import net.voxelpi.voxcloud.controller.api.artifact.ArtifactDefinition
import net.voxelpi.voxcloud.controller.api.artifact.ArtifactFilter
import net.voxelpi.voxcloud.controller.api.artifact.ArtifactVersion
import net.voxelpi.voxcloud.controller.api.artifact.catalog.ArtifactCatalogSnapshot
import net.voxelpi.voxcloud.controller.api.artifact.catalog.ArtifactCatalogState
import net.voxelpi.voxcloud.controller.api.artifact.repository.ArtifactInstallation
import net.voxelpi.voxcloud.controller.api.artifact.repository.ArtifactInstallationMeta
import java.nio.file.Path

/**
 * An artifact source with a specific configuration.
 * @property source The artifact source.
 * @property config The configuration of the artifact source.
 */
public data class ArtifactConfiguredSource<C : ArtifactConfig, D : ArtifactCatalogState, F : ArtifactFilter, M : ArtifactInstallationMeta<V>, out S : ArtifactSource<C, D, F, M, V>, V : ArtifactVersion>(
    val source: S,
    val config: C,
    val id: String,
) {

    public val definitionTypeToken: TypeToken<ArtifactDefinition<C>>
        get() = source.definitionTypeToken

    public val catalogSnapshotTypeToken: TypeToken<ArtifactCatalogSnapshot<D>>
        get() = source.catalogSnapshotTypeToken

    public val filterTypeToken: TypeToken<F>
        get() = source.filterTypeToken

    public val fileMetaTypeToken: TypeToken<M>
        get() = source.fileMetaTypeToken

    public val versionTypeToken: TypeToken<V>
        get() = source.versionTypeToken

    /**
     * Fetches the latest state of the artifact catalog from the source.
     *
     * @param previousState The previous state of the artifact, or null if none is available.
     * @return The fetched state if successful.
     */
    public suspend fun fetchCatalogState(previousState: D?): Result<D> {
        return source.fetchCatalogState(config, previousState)
    }

    /**
     * Checks if the given [version] is available in the catalog of the artifact.
     *
     * @param catalog The current state of the catalog of the artifact.
     * @param version The version that should be checked.
     * @return Whether the version is available in the catalog.
     */
    public fun isVersionInCatalog(catalog: D, version: V): Boolean {
        return source.isVersionInCatalog(config, catalog, version)
    }

    /**
     * Selects the newer version.
     */
    public fun selectNewerVersion(catalog: D, version1: V, version2: V): V {
        return source.selectNewerVersion(config, catalog, version1, version2)
    }

    /**
     * Selects the newer version or null if both are null.
     */
    public fun selectNewerVersionOrNull(catalog: D, version1: V?, version2: V?): V? {
        return source.selectNewerVersionOrNull(config, catalog, version1, version2)
    }

    /**
     * Checks whether the given [filter] accepts the given [version]
     */
    public fun doesFilterAcceptVersion(catalog: D, filter: F, version: V): Boolean {
        return source.doesFilterAcceptVersion(config, catalog, filter, version)
    }

    /**
     * Returns a relative path to the directory for the given [version] of the artifact.
     * The path is relative to the base directory of the repository.
     *
     * @param catalog The catalog of the artifact.
     * @param version The version of which the artifact directory should be returned.
     */
    public fun repositoryVersionDirectory(catalog: D, version: V): Path {
        return source.repositoryVersionDirectory(id, config, catalog, version)
    }

    /**
     * Returns the name for the given installation file for the given [version] of the artifact.
     *
     * @param catalog The catalog of the artifact.
     * @param version The version of which the artifact name should be returned.
     */
    public fun repositoryVersionInstallationFile(catalog: D, version: V): String {
        return source.repositoryVersionInstallationFile(id, config, catalog, version)
    }

    /**
     * Installs an artifact version to the local artifact repository.
     *
     * @param catalog The catalog of the artifact.
     * @param version The version of the artifact that should be installed.
     * @return The [ArtifactInstallation] of the downloaded artifact.
     */
    public suspend fun downloadVersion(
        catalog: D,
        version: V,
        destination: Path,
    ): Result<M> {
        return source.downloadVersion(config, catalog, version, destination)
    }

    /**
     * Returns the newest version available in the catalog of the artifact that passes the given [filter].
     *
     * @param catalog The catalog of the artifact.
     * @param filter The filter that the version has to pass.
     * @return The newest version that passes the filter, of `null` if no such version exists.
     */
    public fun newestCatalogVersion(
        catalog: D,
        filter: F,
    ): V? {
        return source.newestCatalogVersion(config, catalog, filter)
    }

    /**
     * Selects the newest version from the given [versions].
     */
    public fun selectNewestInstalledVersion(
        catalog: D,
        versions: Iterable<Pair<V, ArtifactInstallation<M>>>,
    ): V? {
        return source.selectNewestInstalledVersion(config, catalog, versions)
    }

    /**
     * Additional jvm parameters that should be applied.
     */
    public fun jvmParameters(catalog: D, version: V): List<String> {
        return source.jvmParameters(config, catalog, version)
    }
}
