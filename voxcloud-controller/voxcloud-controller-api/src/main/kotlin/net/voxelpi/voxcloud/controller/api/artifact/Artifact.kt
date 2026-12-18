package net.voxelpi.voxcloud.controller.api.artifact

import net.voxelpi.voxcloud.cloud.api.util.Change
import net.voxelpi.voxcloud.controller.api.artifact.source.ArtifactConfig
import net.voxelpi.voxcloud.controller.api.artifact.source.ArtifactCatalog
import net.voxelpi.voxcloud.controller.api.artifact.source.ArtifactCatalogSnapshot
import net.voxelpi.voxcloud.controller.api.artifact.source.ArtifactFileData
import net.voxelpi.voxcloud.controller.api.artifact.source.ArtifactFileMeta
import net.voxelpi.voxcloud.controller.api.artifact.source.ArtifactFilter
import net.voxelpi.voxcloud.controller.api.artifact.source.ArtifactSource
import net.voxelpi.voxcloud.controller.api.artifact.source.ArtifactVersion

public interface Artifact<C : ArtifactConfig, D : ArtifactCatalog, F : ArtifactFilter, M : ArtifactFileMeta<V>, out S : ArtifactSource<C, D, F, M, V>, V : ArtifactVersion> {

    public val id: String

    public val source: S

    public val config: C

    public val catalog: ArtifactCatalogSnapshot<D>

    public val tags: Map<String, ArtifactTag<F, V>>

    public val versions: Map<V, ArtifactFileData<M>>

    public suspend fun fetch(): Result<ArtifactCatalogSnapshot<D>>

    public suspend fun install(version: V): Result<ArtifactFileData<M>>

    public suspend fun createTag(tagId: String, filter: F): Result<V>

    public suspend fun createTag(tagId: String, filter: F, version: V): Result<V>

    public suspend fun updateTag(tagId: String): Result<Change<V>>

    /**
     * Deletes the tag with the given [tagId]. If the tag exists the installed version is returned, otherwise is null returned.
     */
    public fun deleteTag(tagId: String): Result<ArtifactTag<F, V>?>

    public fun latestVersion(filter: F): V?

    /**
     * Check if the given version is installed.
     */
    public fun isVersionInstalled(version: V): Boolean {
        return version in versions
    }

    /**
     * Checks if the given version is available for installation.
     */
    public fun isVersionAvailable(version: V): Boolean {
        return source.isVersionAvailable(config, catalog.state, version)
    }
}
