package net.voxelpi.voxcloud.controller.api.artifact

import net.voxelpi.voxcloud.controller.api.artifact.catalog.ArtifactCatalog
import net.voxelpi.voxcloud.controller.api.artifact.catalog.ArtifactCatalogState
import net.voxelpi.voxcloud.controller.api.artifact.repository.ArtifactInstallation
import net.voxelpi.voxcloud.controller.api.artifact.repository.ArtifactInstallationMeta
import net.voxelpi.voxcloud.controller.api.artifact.repository.ArtifactRepository
import net.voxelpi.voxcloud.controller.api.artifact.source.ArtifactConfiguredSource
import net.voxelpi.voxcloud.controller.api.artifact.tags.ArtifactTagList
import java.nio.file.Path

public interface Artifact<D : ArtifactCatalogState, F : ArtifactFilter, M : ArtifactInstallationMeta<V>, out S : ArtifactConfiguredSource<*, D, F, M, *, V>, V : ArtifactVersion> {

    /**
     * The id of this artifact.
     */
    public val id: String

    /**
     * The source of this artifact.
     */
    public val source: S

    /**
     * The catalog of this artifact.
     */
    public val catalog: ArtifactCatalog<D, F, V>

    /**
     * The local repository of this artifact.
     */
    public val repository: ArtifactRepository<F, M, V>

    /**
     * The tag list of this artifact.
     */
    public val tags: ArtifactTagList<F, V>

    /**
     * Returns the latest known version.
     */
    public fun newestKnownVersion(filter: F): V?

    /**
     * Creates a hard link to an artifact at the given [destination].
     */
    public fun deployArtifactAt(tagId: String, destination: Path): Result<ArtifactDeployment>

    /**
     * Finds all usages of this artifact.
     */
    public fun collectUsage(): List<ArtifactUsage<V>>

    /**
     * Removes unused versions from this repository.
     */
    public suspend fun purge(): Result<List<ArtifactInstallation<M>>>
}
