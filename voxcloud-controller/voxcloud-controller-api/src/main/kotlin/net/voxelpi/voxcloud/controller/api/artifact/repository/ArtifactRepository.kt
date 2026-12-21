package net.voxelpi.voxcloud.controller.api.artifact.repository

import net.voxelpi.voxcloud.controller.api.artifact.ArtifactFilter
import net.voxelpi.voxcloud.controller.api.artifact.ArtifactVersion

public interface ArtifactRepository<F : ArtifactFilter, M : ArtifactInstallationMeta<V>, V : ArtifactVersion> {

    /**
     * Returns all versions that are currently installed.
     */
    public val versions: Set<V>

    /**
     * Returns all installations that are currently installed.
     */
    public val content: Map<V, ArtifactInstallation<M>>

    /**
     * Returns a specific artifact version.
     */
    public operator fun get(version: V): ArtifactInstallation<M>?

    /**
     * Whether a given version exists in the repository.
     */
    public operator fun contains(version: V): Boolean

    /**
     * Installs a specific version of the artifact from the catalog into the repository.
     */
    public suspend fun install(version: V): Result<ArtifactInstallation<M>>

    /**
     * Uninstalls a specific version of the artifact from the repository.
     */
    public suspend fun uninstall(version: V): Result<ArtifactInstallation<M>?>

    /**
     * Returns the newest version available in this repository that passes the given [filter].
     *
     * @param filter The filter that the version has to pass.
     * @return The newest version that passes the filter, of `null` if no such version exists in this repository.
     */
    public fun newestVersion(
        filter: F,
    ): V?
}
