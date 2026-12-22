package net.voxelpi.voxcloud.controller.api.artifact.catalog

import net.voxelpi.voxcloud.controller.api.artifact.ArtifactFilter
import net.voxelpi.voxcloud.controller.api.artifact.ArtifactVersion
import java.time.Instant

public interface ArtifactCatalog<D : ArtifactCatalogState, F : ArtifactFilter, V : ArtifactVersion> {

    /**
     * The current snapshot of the catalog.
     */
    public val snapshot: ArtifactCatalogSnapshot<D>

    /**
     * The current state of the catalog.
     */
    public val state: D
        get() = snapshot.state

    /**
     * When the catalog was last fetched.
     */
    public val fetched: Instant?
        get() = snapshot.fetched

    /**
     * Whether a given version exists in the catalog.
     */
    public operator fun contains(version: V): Boolean

    /**
     * Fetches the latest state of the catalog from the source.
     */
    public suspend fun fetch(): Result<D>

    /**
     * Returns the newest version available in this catalog that passes the given [filter].
     *
     * @param filter The filter that the version has to pass.
     * @return The newest version that passes the filter, of `null` if no such version exists.
     */
    public fun newestVersion(
        filter: F,
    ): V?

    /**
     * Additional jvm flags that should be applied for a given [version].
     */
    public fun jvmFlags(version: V): List<String>
}
