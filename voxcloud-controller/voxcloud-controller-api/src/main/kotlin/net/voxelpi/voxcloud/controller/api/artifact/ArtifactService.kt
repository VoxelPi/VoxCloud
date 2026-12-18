package net.voxelpi.voxcloud.controller.api.artifact

import net.voxelpi.voxcloud.controller.api.artifact.source.ArtifactConfig
import net.voxelpi.voxcloud.controller.api.artifact.source.ArtifactCatalog
import net.voxelpi.voxcloud.controller.api.artifact.source.ArtifactFileMeta
import net.voxelpi.voxcloud.controller.api.artifact.source.ArtifactFilter
import net.voxelpi.voxcloud.controller.api.artifact.source.ArtifactSource
import net.voxelpi.voxcloud.controller.api.artifact.source.ArtifactVersion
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
    public val artifacts: Map<String, Artifact<*, *, *, *, *, *>>

    /**
     * All artifact sources that are registered.
     */
    public val sources: Map<String, ArtifactSource<*, *, *, *, *>>

    /**
     * Returns all artifacts that have a source of the given [sourceClass].
     */
    public fun <C : ArtifactConfig, D : ArtifactCatalog, F : ArtifactFilter, M : ArtifactFileMeta<V>, S : ArtifactSource<C, D, F, M, V>, V : ArtifactVersion> artifactsWithSource(sourceClass: KClass<S>): Map<String, Artifact<C, D, F, M, S, V>>

    /**
     * Returns all artifacts that are of the given [type].
     */
    public fun <A : Artifact<*, *, *, *, *, *>> artifactsWithType(type: KType): Map<String, A>

    /**
     * Creates a hard link to an artifact at the given [destination].
     */
    public fun createArtifactLinkAt(descriptor: ArtifactDescriptor, destination: Path): Result<ArtifactInstallation>
}

/**
 * Returns all artifacts that have a source of the given source [S].
 */
public inline fun <C : ArtifactConfig, D : ArtifactCatalog, F : ArtifactFilter, M : ArtifactFileMeta<V>, reified S : ArtifactSource<C, D, F, M, V>, V : ArtifactVersion> ArtifactService.artifactsWithSource(): Map<String, Artifact<C, D, F, M, S, V>> {
    return artifactsWithSource(S::class)
}
