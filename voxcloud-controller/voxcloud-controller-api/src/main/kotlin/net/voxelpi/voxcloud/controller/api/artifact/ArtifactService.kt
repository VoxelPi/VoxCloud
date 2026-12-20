package net.voxelpi.voxcloud.controller.api.artifact

import net.voxelpi.voxcloud.controller.api.artifact.catalog.ArtifactCatalogState
import net.voxelpi.voxcloud.controller.api.artifact.repository.ArtifactInstallationMeta
import net.voxelpi.voxcloud.controller.api.artifact.source.ArtifactConfiguredSource
import net.voxelpi.voxcloud.controller.api.artifact.source.ArtifactSource
import java.nio.file.Path
import kotlin.reflect.KClass
import kotlin.reflect.KType

/**
 * Manages artifacts on the controller.
 */
public interface ArtifactService {

    /**
     * All artifacts that are registered.
     */
    public val artifacts: Map<String, Artifact<*, *, *, *, *>>

    /**
     * All artifact sources that are registered.
     */
    public val sources: Map<String, ArtifactSource<*, *, *, *, *>>

    /**
     * Returns all artifacts that have a source of the given [sourceClass].
     */
    public fun <C : ArtifactConfig, D : ArtifactCatalogState, F : ArtifactFilter, M : ArtifactInstallationMeta<V>, S : ArtifactSource<C, D, F, M, V>, V : ArtifactVersion> artifactsWithSource(
        sourceClass: KClass<S>,
    ): Map<String, Artifact<D, F, M, ArtifactConfiguredSource<C, D, F, M, S, V>, V>>

    /**
     * Returns all artifacts that are of the given [type].
     */
    public fun <A : Artifact<*, *, *, *, *>> artifactsWithType(
        type: KType,
    ): Map<String, A>

    /**
     * Creates a hard link to an artifact at the given [destination].
     */
    public fun createArtifactLinkAt(descriptor: ArtifactDescriptor, destination: Path): Result<ArtifactDeployment>
}

/**
 * Returns all artifacts that have a source of the given source [S].
 */
public inline fun <C : ArtifactConfig, D : ArtifactCatalogState, F : ArtifactFilter, M : ArtifactInstallationMeta<V>, reified S : ArtifactSource<C, D, F, M, V>, V : ArtifactVersion> ArtifactService.artifactsWithSource(): Map<String, Artifact<D, F, M, ArtifactConfiguredSource<C, D, F, M, S, V>, V>> {
    return artifactsWithSource(S::class)
}
